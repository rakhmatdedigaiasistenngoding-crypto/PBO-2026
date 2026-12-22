# region HEADER & EDUKASI VERSI 3d20
"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d20 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3d20.py
Versi Program : Versi 3d20 (Interface & Strategy Pattern: StrategiPromo)

Deskripsi & Evolusi dari Versi 3d10 ke Versi 3d20:
Melanjutkan fondasi `abstract class Barang` dan `abstract class Pelanggan`
dari Versi 3d10, Versi 3d20 memperkenalkan kontrak `interface` dan pola
desain *Strategy Pattern*:
1. Kontrak `StrategiPromo(ABC)` (padanan `interface StrategiPromo` di Java):
   - Kelas abstrak murni tanpa state atribut yang mendefinisikan kontrak:
     `get_nama_promo()`, `get_deskripsi_promo()`, dan
     `hitung_potongan_promo(daftar_item, total_tagihan)`.
2. Empat Implementasi Strategi Konkret (mewarisi kontrak `StrategiPromo`):
   - `PromoNormal`      : Potongan Rp 0 (harga normal setelah diskon kondisi).
   - `PromoJumatBerkah` : Diskon ekstra 10% khusus item kategori "Sembako"
                          atau "Minuman" jika total tagihan >= Rp 30.000.
   - `PromoHariRaya`    : Potongan langsung Rp 10.000 jika total >= Rp 75.000.
   - `PromoBundling`    : Potongan Rp 2.500 per kelipatan 3 unit SKU yang sama.
3. Open-Closed Principle (OCP) pada `Transaksi` & `Kasir`:
   - `Transaksi` memegang referensi bertipe kontrak `StrategiPromo` yang
     dapat ditukar saat runtime lewat `terapkan_strategi_promo(...)` sebelum
     proses redeem poin member.
4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
   - BRG13 : Kecap Manis Botol 600 ml (BarangKonsumsi, LAYAK)
   - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, Minuman, DISKON 20%)
   - BRG17 : Pasta Gigi Perlindungan Enamel 120 g (BarangRumahTangga, DISKON 15%)
   - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)

Catatan Komparasi C++ & Java (Aturan 13):
- Di Java, kontrak murni memakai kata kunci `interface` dan kelas anak
  memakai `implements StrategiPromo`. Di C++, kontrak murni dibangun dengan
  *pure virtual class* (semua method `virtual ... = 0;`).
- Di Python, tidak ada kata kunci `interface` terpisah; standar resminya
  menggunakan `abc.ABC` berisi murni `@abstractmethod` tanpa `__init__`
  state atribut sehingga bertindak sebagai kontrak interface murni.

Standar Penamaan Internasional (PEP 8):
- Interface / Class : PascalCase (`StrategiPromo`, `PromoNormal`, `PromoJumatBerkah`)
- Method / Variabel : snake_case (`terapkan_strategi_promo`, `hitung_total_setelah_promo`)
- Konstanta         : UPPER_SNAKE_CASE (`MIN_BELANJA_JUMAT`, `POTONGAN_PER_PAKET`)
- Atribut           : `_atribut` (protected konvensi) vs `__atribut` (private mangling)
============================================================================
"""
# endregion

from __future__ import annotations

from abc import ABC, abstractmethod
from datetime import date, datetime
import sys


# ============================================================================
# MULAI LOGIKA PROGRAM UTAMA
# ============================================================================

# region KONTRAK INTERFACE & IMPLEMENTASI STRATEGY PATTERN (STRATEGIPROMO)


# FIRST-INTRODUCTION RULE (3d20): `StrategiPromo(ABC)` tanpa `__init__` dan hanya
# berisi `@abstractmethod` berfungsi sebagai `interface` murni di Python.
class StrategiPromo(ABC):
    @abstractmethod
    def get_nama_promo(self) -> str:
        ...

    @abstractmethod
    def get_deskripsi_promo(self) -> str:
        ...

    @abstractmethod
    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        ...


class PromoNormal(StrategiPromo):
    def get_nama_promo(self) -> str:
        return "Tanpa Promo"

    def get_deskripsi_promo(self) -> str:
        return "Harga normal setelah diskon kondisi produk"

    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        return 0


class PromoJumatBerkah(StrategiPromo):
    MIN_BELANJA_JUMAT = 30000
    PERSEN_DISKON = 10

    def get_nama_promo(self) -> str:
        return "Promo Jumat Berkah"

    def get_deskripsi_promo(self) -> str:
        return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)"

    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        if daftar_item is None or total_tagihan < self.MIN_BELANJA_JUMAT:
            return 0
        subtotal_eligible = 0
        for item in daftar_item:
            barang = item.get_barang()
            if barang is None:
                continue
            kategori = barang.get_kategori()
            if kategori.lower() in ("sembako", "minuman"):
                subtotal_eligible += item.hitung_subtotal()
        potongan = (subtotal_eligible * self.PERSEN_DISKON) // 100
        return min(total_tagihan, max(0, potongan))


class PromoHariRaya(StrategiPromo):
    MIN_BELANJA_HARI_RAYA = 75000
    POTONGAN_TETAP = 10000

    def get_nama_promo(self) -> str:
        return "Promo Hari Raya"

    def get_deskripsi_promo(self) -> str:
        return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)"

    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        if total_tagihan < self.MIN_BELANJA_HARI_RAYA:
            return 0
        return min(total_tagihan, self.POTONGAN_TETAP)


class PromoBundling(StrategiPromo):
    KELIPATAN_UNIT = 3
    POTONGAN_PER_PAKET = 2500

    def get_nama_promo(self) -> str:
        return "Promo Bundling"

    def get_deskripsi_promo(self) -> str:
        return "Potongan Rp 2.500 per kelipatan 3 unit produk yang sama"

    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        if daftar_item is None or total_tagihan <= 0:
            return 0
        # Gabungkan kuantitas per kode SKU agar scan berulang produk yang sama tetap terhitung bundling.
        qty_per_sku: dict[str, int] = {}
        for item in daftar_item:
            barang = item.get_barang()
            if barang is None:
                continue
            kode = barang.get_kode().upper()
            qty_per_sku[kode] = qty_per_sku.get(kode, 0) + item.get_kuantitas()
        total_potongan = 0
        for qty in qty_per_sku.values():
            if qty >= self.KELIPATAN_UNIT:
                total_potongan += (qty // self.KELIPATAN_UNIT) * self.POTONGAN_PER_PAKET
        return min(total_tagihan, max(0, total_potongan))


# endregion

# region HIERARKI 1: ABSTRACT CLASS BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA


# Dipertahankan dari Versi 3d10: `ABC` + `@abstractmethod` mencegah `Barang(...)` langsung.
# Lihat referensi dasar hierarki & override di Program_Kasir_3c30.py Bagian "HIERARKI 1".
class Barang(ABC):
    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int) -> None:
        self._kode = kode
        self._nama = nama
        self._kategori = kategori
        self._harga = max(0, harga)
        self._stok = max(0, stok)

    @staticmethod
    def format_rupiah(nominal: int) -> str:
        if nominal == 0:
            return "0"
        negatif = nominal < 0
        teks_angka = str(-nominal if negatif else nominal)
        hasil_terbalik: list[str] = []
        penghitung = 0
        for i in range(len(teks_angka) - 1, -1, -1):
            hasil_terbalik.append(teks_angka[i])
            penghitung += 1
            if penghitung % 3 == 0 and i > 0:
                hasil_terbalik.append(".")
        hasil = "".join(reversed(hasil_terbalik))
        return ("-" + hasil) if negatif else hasil

    def get_kode(self) -> str: return self._kode
    def get_nama(self) -> str: return self._nama
    def get_kategori(self) -> str: return self._kategori
    def get_harga(self) -> int: return self._harga
    def get_stok(self) -> int: return self._stok

    def set_stok(self, stok_baru: int) -> None:
        if stok_baru >= 0:
            self._stok = stok_baru

    def is_stok_cukup(self, kuantitas: int) -> bool:
        return 0 < kuantitas <= self._stok

    def kurangi_stok(self, kuantitas: int) -> None:
        if self.is_stok_cukup(kuantitas):
            self._stok -= kuantitas

    @abstractmethod
    def is_layak_jual(self) -> bool:
        ...

    @abstractmethod
    def hitung_harga_jual(self) -> int:
        ...

    @abstractmethod
    def get_label_status_jual(self) -> str:
        ...

    @abstractmethod
    def get_jenis_subclass(self) -> str:
        ...

    @abstractmethod
    def get_info_khusus(self) -> str:
        ...

    def tampilkan_baris(self, no_urut: int) -> None:
        print(
            f"| {no_urut:2d} | {self._kode:<6s} | {self._nama:<44s} | "
            f"{self.get_jenis_subclass():<17s} | "
            f"Rp {self.format_rupiah(self.hitung_harga_jual()):>9s} | "
            f"{self._stok:4d} | {self.get_label_status_jual():<11s} |"
        )

    def tampilkan_detail(self) -> None:
        print(f"Kode            : {self._kode}")
        print(f"Nama            : {self._nama}")
        print(f"Kategori        : {self._kategori}")
        print(
            f"Harga Normal    : Rp {self.format_rupiah(self._harga)} "
            f"| Harga Jual: Rp {self.format_rupiah(self.hitung_harga_jual())} "
            f"| Stok: {self._stok}"
        )


class BarangKonsumsi(Barang):
    TANGGAL_REFERENSI = date(2026, 12, 1)

    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int, tanggal_kadaluarsa: str) -> None:
        super().__init__(kode, nama, kategori, harga, stok)
        self.__tanggal_kadaluarsa = tanggal_kadaluarsa

    def get_tanggal_kadaluarsa(self) -> str:
        return self.__tanggal_kadaluarsa

    def hitung_sisa_hari(self) -> int:
        try:
            tgl_exp = datetime.strptime(self.__tanggal_kadaluarsa, "%d-%m-%Y").date()
            return (tgl_exp - self.TANGGAL_REFERENSI).days
        except ValueError:
            return sys.maxsize

    def is_mendekati_kadaluarsa(self, sisa_hari_ambang: int) -> bool:
        sisa = self.hitung_sisa_hari()
        return 0 <= sisa <= sisa_hari_ambang

    def is_layak_jual(self) -> bool:
        return self._stok > 0 and self.hitung_sisa_hari() >= 0

    def hitung_harga_jual(self) -> int:
        if self.is_layak_jual() and self.hitung_sisa_hari() <= 14:
            return (self._harga * 80) // 100
        return self._harga

    def get_label_status_jual(self) -> str:
        if not self.is_layak_jual():
            return "TIDAK LAYAK"
        if self.hitung_sisa_hari() <= 14:
            return "DISKON 20%"
        return "LAYAK"

    def get_jenis_subclass(self) -> str:
        return "BarangKonsumsi"

    def get_info_khusus(self) -> str:
        return f"[Info Konsumsi | Exp: {self.__tanggal_kadaluarsa}]"

    def tampilkan_detail(self) -> None:
        print(f"[Konsumsi] {self._kode} - {self._nama}")
        print(f"Kategori        : {self._kategori}")
        print(
            f"Harga Normal    : Rp {self.format_rupiah(self._harga)} "
            f"| Harga Jual: Rp {self.format_rupiah(self.hitung_harga_jual())} "
            f"| Stok: {self._stok}"
        )
        print(f"Tgl. Kadaluarsa : {self.__tanggal_kadaluarsa} | Status Jual: {self.get_label_status_jual()}")
        if not self.is_layak_jual():
            print("[DITOLAK] Produk sudah melewati tanggal kedaluwarsa, dilarang dijual!")
        elif self.is_mendekati_kadaluarsa(14):
            print("[PROMO] Mendekati kedaluwarsa (<= 14 hari): otomatis diskon 20%!")


class BarangRumahTangga(Barang):
    @staticmethod
    def __is_kondisi_valid(kondisi: str) -> bool:
        return kondisi in ("BAIK", "RUSAK_RINGAN", "RUSAK_BERAT")

    def __init__(
        self,
        kode: str,
        nama: str,
        kategori: str,
        harga: int,
        stok: int,
        kondisi_kemasan: str = "BAIK",
    ) -> None:
        super().__init__(kode, nama, kategori, harga, stok)
        self.__kondisi_kemasan = kondisi_kemasan if self.__is_kondisi_valid(kondisi_kemasan) else "BAIK"

    def get_kondisi_kemasan(self) -> str:
        return self.__kondisi_kemasan

    def set_kondisi_kemasan(self, kondisi: str) -> None:
        if self.__is_kondisi_valid(kondisi):
            self.__kondisi_kemasan = kondisi

    def is_layak_jual(self) -> bool:
        return self._stok > 0 and self.__kondisi_kemasan != "RUSAK_BERAT"

    def hitung_harga_jual(self) -> int:
        if self.__kondisi_kemasan == "RUSAK_RINGAN":
            return (self._harga * 85) // 100
        return self._harga

    def get_label_status_jual(self) -> str:
        if not self.is_layak_jual():
            return "TIDAK LAYAK"
        if self.__kondisi_kemasan == "RUSAK_RINGAN":
            return "DISKON 15%"
        return "LAYAK"

    def get_jenis_subclass(self) -> str:
        return "BarangRumahTangga"

    def get_info_khusus(self) -> str:
        return f"[Info Rumah Tangga | Kemasan: {self.__kondisi_kemasan}]"

    def tampilkan_detail(self) -> None:
        print(f"[Rumah Tangga] {self._kode} - {self._nama}")
        print(f"Kategori        : {self._kategori}")
        print(
            f"Harga Normal    : Rp {self.format_rupiah(self._harga)} "
            f"| Harga Jual: Rp {self.format_rupiah(self.hitung_harga_jual())} "
            f"| Stok: {self._stok}"
        )
        print(f"Kondisi Kemasan : {self.__kondisi_kemasan} | Status Jual: {self.get_label_status_jual()}")
        if self.__kondisi_kemasan == "RUSAK_RINGAN":
            print("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!")
        elif self.__kondisi_kemasan == "RUSAK_BERAT":
            print("[DITOLAK] Kemasan rusak berat, dilarang dijual!")


# endregion

# region HIERARKI 2: ABSTRACT CLASS PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER


class Pelanggan(ABC):
    def __init__(self, id_pelanggan: str, nama_pelanggan: str) -> None:
        self._id_pelanggan = id_pelanggan
        self._nama_pelanggan = nama_pelanggan

    def get_id_pelanggan(self) -> str: return self._id_pelanggan
    def get_nama_pelanggan(self) -> str: return self._nama_pelanggan

    @abstractmethod
    def get_jenis_pelanggan(self) -> str:
        ...

    @abstractmethod
    def hitung_poin_baru(self, total_belanja: int) -> int:
        ...

    @abstractmethod
    def proses_poin_belanja(self, total_belanja: int) -> int:
        ...

    @abstractmethod
    def tampilkan_info(self) -> None:
        ...

    def get_ringkasan_status(self) -> str:
        return f"{self._nama_pelanggan} [{self.get_jenis_pelanggan()}]"


class PelangganReguler(Pelanggan):
    def get_jenis_pelanggan(self) -> str:
        return "Reguler"

    def hitung_poin_baru(self, total_belanja: int) -> int:
        return 0

    def proses_poin_belanja(self, total_belanja: int) -> int:
        return 0

    def tampilkan_info(self) -> None:
        print(
            f"| {self._id_pelanggan:<8s} | {self._nama_pelanggan:<16s} | "
            f"{'Reguler':<10s} | {'-':<14s} | {'0 poin':>10s} |"
        )


class PelangganMember(Pelanggan):
    RUPIAH_PER_POIN = 100
    MIN_REDEEM_POIN = 1000

    def __init__(
        self,
        id_pelanggan: str,
        nama_pelanggan: str,
        no_member: str,
        poin_awal: int = 0,
    ) -> None:
        super().__init__(id_pelanggan, nama_pelanggan)
        self.__no_member = no_member
        self.__poin = max(0, poin_awal)

    def get_no_member(self) -> str: return self.__no_member
    def get_poin(self) -> int: return self.__poin

    def redeem_poin(self, jumlah_poin: int) -> int:
        if jumlah_poin <= 0 or jumlah_poin < self.MIN_REDEEM_POIN or jumlah_poin > self.__poin:
            return 0
        self.__poin -= jumlah_poin
        return jumlah_poin

    def get_jenis_pelanggan(self) -> str:
        return "Member"

    def hitung_poin_baru(self, total_belanja: int) -> int:
        return max(0, total_belanja) // self.RUPIAH_PER_POIN

    def proses_poin_belanja(self, total_belanja: int) -> int:
        poin_baru = self.hitung_poin_baru(total_belanja)
        self.__poin += poin_baru
        return poin_baru

    def get_ringkasan_status(self) -> str:
        return (
            f"{self._nama_pelanggan} [Member: {self.__no_member} "
            f"| Saldo Poin: {Barang.format_rupiah(self.__poin)} poin]"
        )

    def tampilkan_info(self) -> None:
        print(
            f"| {self._id_pelanggan:<8s} | {self._nama_pelanggan:<16s} | "
            f"{'Member':<10s} | {self.__no_member:<14s} | "
            f"{Barang.format_rupiah(self.__poin):>5s} poin |"
        )


# endregion

# region ITEMBELANJA, TRANSAKSI & KASIR CONTROLLER


class ItemBelanja:
    def __init__(self, barang: Barang, kuantitas: int) -> None:
        self.__barang = barang
        self.__kuantitas = max(1, kuantitas)

    def get_barang(self) -> Barang: return self.__barang
    def get_kuantitas(self) -> int: return self.__kuantitas

    def hitung_subtotal(self) -> int:
        return 0 if self.__barang is None else self.__barang.hitung_harga_jual() * self.__kuantitas

    def tampilkan_baris_item(self, no_urut: int) -> None:
        if self.__barang is None:
            return
        print(
            f"{no_urut}. {self.__barang.get_nama():<42s} x {self.__kuantitas:3d} "
            f"@ Rp {Barang.format_rupiah(self.__barang.hitung_harga_jual()):>7s} "
            f"= Rp {Barang.format_rupiah(self.hitung_subtotal()):>9s}"
        )


class Transaksi:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3d20"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    def __init__(self, no_transaksi: str, pelanggan: Pelanggan) -> None:
        self.__no_transaksi = no_transaksi
        self.__pelanggan = pelanggan
        self.__daftar_item: list[ItemBelanja] = []
        # Transaksi bergantung pada kontrak interface StrategiPromo (Loose Coupling).
        self.__strategi_promo: StrategiPromo = PromoNormal()
        self.__potongan_promo = 0
        self.__poin_ditukar = 0
        self.__potongan_poin = 0
        self.__uang_bayar = 0
        self.__poin_didapat = 0

    @staticmethod
    def cari_barang_by_kode(kode_barang: str | None, etalase: list[Barang] | None) -> Barang | None:
        if kode_barang is None or etalase is None:
            return None
        kode_normal = kode_barang.strip().lower()
        if not kode_normal:
            return None
        for b in etalase:
            if b is not None and b.get_kode().lower() == kode_normal:
                return b
        return None

    def __buat_ringkasan_pembayaran(self) -> list[str]:
        baris = [
            f"Total Belanja         : Rp {Barang.format_rupiah(self.hitung_total_tagihan())}",
            f"Strategi Promo        : {self.__strategi_promo.get_nama_promo()}",
        ]
        if self.__potongan_promo > 0:
            baris.append(f"Potongan Promo        : -Rp {Barang.format_rupiah(self.__potongan_promo)}")
            baris.append(f"Total Setelah Promo   : Rp {Barang.format_rupiah(self.hitung_total_setelah_promo())}")
        else:
            baris.append("Potongan Promo        : Rp 0")
        if self.__poin_ditukar > 0:
            baris.append(
                f"Redeem Poin ({self.__poin_ditukar} pt) : -Rp {Barang.format_rupiah(self.__potongan_poin)}"
            )
        baris.extend([
            f"Total Tagihan Akhir   : Rp {Barang.format_rupiah(self.hitung_total_akhir())}",
            f"Uang Dibayar          : Rp {Barang.format_rupiah(self.__uang_bayar)}",
            f"Uang Kembalian        : Rp {Barang.format_rupiah(self.hitung_kembalian())}",
            f"Poin Transaksi Ini    : +{Barang.format_rupiah(self.__poin_didapat)} poin",
        ])
        if self.__pelanggan is not None:
            baris.append(f"Status Pelanggan      : {self.__pelanggan.get_ringkasan_status()}")
        return baris

    def get_no_transaksi(self) -> str: return self.__no_transaksi
    def get_strategi_promo(self) -> StrategiPromo: return self.__strategi_promo
    def get_potongan_promo(self) -> int: return self.__potongan_promo
    def get_uang_bayar(self) -> int: return self.__uang_bayar
    def get_poin_ditukar(self) -> int: return self.__poin_ditukar
    def get_potongan_poin(self) -> int: return self.__potongan_poin
    def set_uang_bayar(self, nominal: int) -> None: self.__uang_bayar = nominal if nominal >= 0 else 0
    def is_keranjang_kosong(self) -> bool: return len(self.__daftar_item) == 0

    def hitung_qty_di_keranjang(self, barang: Barang) -> int:
        return sum(item.get_kuantitas() for item in self.__daftar_item if item.get_barang() is barang)

    def tambah_item(
        self,
        barang_atau_kode: Barang | str | None,
        kuantitas: int | None = None,
        etalase: list[Barang] | None = None,
    ) -> bool:
        if isinstance(barang_atau_kode, str):
            if kuantitas is None or etalase is None:
                return False
            target = Transaksi.cari_barang_by_kode(barang_atau_kode, etalase)
            if target is None:
                return False
            return self.tambah_item(target, kuantitas)

        qty = 1 if kuantitas is None else kuantitas
        if barang_atau_kode is None or qty <= 0:
            return False
        if not barang_atau_kode.is_layak_jual():
            return False
        total_qty = qty + self.hitung_qty_di_keranjang(barang_atau_kode)
        if not barang_atau_kode.is_stok_cukup(total_qty):
            return False
        self.__daftar_item.append(ItemBelanja(barang_atau_kode, qty))
        return True

    def hitung_total_tagihan(self) -> int:
        return sum(item.hitung_subtotal() for item in self.__daftar_item)

    # Dynamic dispatch ke implementasi StrategiPromo yang dipilih saat runtime.
    def terapkan_strategi_promo(self, strategi: StrategiPromo | None) -> int:
        self.__strategi_promo = strategi if strategi is not None else PromoNormal()
        total_tagihan = self.hitung_total_tagihan()
        potongan = self.__strategi_promo.hitung_potongan_promo(self.__daftar_item, total_tagihan)
        self.__potongan_promo = max(0, min(total_tagihan, potongan))
        return self.__potongan_promo

    def hitung_total_setelah_promo(self) -> int:
        return max(0, self.hitung_total_tagihan() - self.__potongan_promo)

    def terapkan_redeem_poin(self, jumlah_poin: int) -> int:
        if not isinstance(self.__pelanggan, PelangganMember):
            return 0
        if jumlah_poin <= 0 or jumlah_poin > self.hitung_total_akhir():
            return 0
        potongan = self.__pelanggan.redeem_poin(jumlah_poin)
        if potongan > 0:
            self.__poin_ditukar += jumlah_poin
            self.__potongan_poin += potongan
        return potongan

    def hitung_total_akhir(self) -> int:
        return max(0, self.hitung_total_setelah_promo() - self.__potongan_poin)

    def is_pembayaran_cukup(self) -> bool:
        return len(self.__daftar_item) > 0 and self.__uang_bayar >= self.hitung_total_akhir()

    def hitung_kembalian(self) -> int:
        total_akhir = self.hitung_total_akhir()
        return (self.__uang_bayar - total_akhir) if self.__uang_bayar >= total_akhir else 0

    def proses_pelunasan(self) -> None:
        if not self.is_pembayaran_cukup():
            return
        for item in self.__daftar_item:
            if item.get_barang() is not None:
                item.get_barang().kurangi_stok(item.get_kuantitas())
        if self.__pelanggan is not None:
            self.__poin_didapat = self.__pelanggan.proses_poin_belanja(self.hitung_total_akhir())

    def cetak_ringkasan_keranjang(self) -> None:
        print("\nRINGKASAN KERANJANG BELANJA (HARGA DINAMIS):")
        print("-" * 82)
        for i, item in enumerate(self.__daftar_item, start=1):
            item.tampilkan_baris_item(i)
        print("-" * 82)
        print(f"TOTAL TAGIHAN BELANJA : Rp {Barang.format_rupiah(self.hitung_total_tagihan())}")

    def cetak_struk(self) -> None:
        print()
        print("=" * 82)
        print("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        print("=" * 82)
        print(f"No. Transaksi         : {self.__no_transaksi}")
        print("Waktu Transaksi       : 01/12/2026 11:00 WIB")
        if self.__pelanggan is not None:
            print(
                f"Pelanggan             : {self.__pelanggan.get_nama_pelanggan()} "
                f"({self.__pelanggan.get_jenis_pelanggan()})"
            )
        print("-" * 82)
        for i, item in enumerate(self.__daftar_item, start=1):
            item.tampilkan_baris_item(i)
            b = item.get_barang()
            if b is not None:
                print(f"   {b.get_info_khusus()}")
        print("-" * 82)
        for baris in self.__buat_ringkasan_pembayaran():
            print(baris)
        print("=" * 82)

    # Referensi format ekspor berkas UTF-8: lihat Program_Kasir_3c30.py Bagian "ekspor_nota_berkas".
    def ekspor_nota_berkas(self, nama_berkas: str) -> None:
        try:
            with open(nama_berkas, "w", encoding="utf-8", newline="\n") as berkas:
                berkas.write("==================================================================================\n")
                berkas.write("                  WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
                berkas.write("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
                berkas.write("==================================================================================\n")
                berkas.write(f"No. Transaksi         : {self.__no_transaksi}\n")
                berkas.write("Waktu Transaksi       : 01/12/2026 11:00 WIB\n")
                berkas.write(
                    f"Kasir / Engine        : PBO {self.VERSI_PROGRAM} "
                    f"(Interface & Strategy Pattern: StrategiPromo)\n"
                )
                berkas.write(
                    f"Identitas             : {self.NAMA_PENGEMBANG} | {self.nama_mahasiswa} "
                    f"({self.npm_mahasiswa} / {self.kelas_mahasiswa})\n"
                )
                berkas.write("----------------------------------------------------------------------------------\n")
                berkas.write(f"{'Nama Barang':<44s}| {'Qty':>3s} | {'Harga':<12s} | {'Subtotal':<13s}\n")
                berkas.write("----------------------------------------------------------------------------------\n")
                for item in self.__daftar_item:
                    b = item.get_barang()
                    if b is None:
                        continue
                    berkas.write(
                        f"{b.get_nama():<44s}| {item.get_kuantitas():3d} | "
                        f"Rp {Barang.format_rupiah(b.hitung_harga_jual()):>9s} | "
                        f"Rp {Barang.format_rupiah(item.hitung_subtotal()):>10s}\n"
                    )
                    berkas.write(f"   {b.get_info_khusus()}\n")
                berkas.write("----------------------------------------------------------------------------------\n")
                for baris in self.__buat_ringkasan_pembayaran():
                    berkas.write(baris + "\n")
                berkas.write("==================================================================================\n")
                berkas.write("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
                berkas.write("                      Terima Kasih Atas Kunjungan Anda!\n")
            print(f"[INFO] Nota resmi berhasil diekspor ke '{nama_berkas}'")
        except OSError:
            print(f"[PERINGATAN] Gagal menulis nota ke berkas '{nama_berkas}'.")


class Kasir:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3d20"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    INPUT_VALID = 1
    INPUT_INVALID = 0
    INPUT_EOF = -1

    def __init__(self, prefix_transaksi: str) -> None:
        self.__prefix_transaksi = prefix_transaksi
        self.__etalase: list[Barang] = []
        self.__daftar_pelanggan: list[Pelanggan] = []
        self.__daftar_strategi_promo: list[StrategiPromo] = []
        self.__total_pelanggan_terlayani = 0
        self.__total_omset_shift = 0
        self.__antrian_token: list[str] = []
        self.__inisialisasi_katalog()
        self.__inisialisasi_pelanggan()
        self.__inisialisasi_strategi_promo()

    # 4 produk baseline Versi 3d20: LAYAK, DISKON 20% (Minuman), DISKON 15%, & TIDAK LAYAK
    def __inisialisasi_katalog(self) -> None:
        self.__etalase = [
            BarangKonsumsi("BRG13", "Kecap Manis Botol 600 ml", "Bumbu Dapur", 21000, 30, "20-10-2027"),
            BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "10-12-2026"),
            BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40, "RUSAK_RINGAN"),
            BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
        ]

    def __inisialisasi_pelanggan(self) -> None:
        self.__daftar_pelanggan = [
            PelangganReguler("PLG-01", "Ibu Sari"),
            PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
            PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
        ]

    # Daftar strategi promo disimpan polimorfik dalam list[StrategiPromo].
    def __inisialisasi_strategi_promo(self) -> None:
        self.__daftar_strategi_promo = [
            PromoNormal(),
            PromoJumatBerkah(),
            PromoHariRaya(),
            PromoBundling(),
        ]

    def __buat_nomor_transaksi(self, urutan: int) -> str:
        return f"{self.__prefix_transaksi}{urutan:03d}"

    def __baca_bilangan_bulat(self) -> tuple[int, int]:
        while not self.__antrian_token:
            baris = sys.stdin.readline()
            if not baris:
                return (self.INPUT_EOF, 0)
            self.__antrian_token.extend(baris.split())
        teks = self.__antrian_token.pop(0)
        try:
            return (self.INPUT_VALID, int(teks))
        except ValueError:
            self.__antrian_token.clear()
            return (self.INPUT_INVALID, 0)

    def __baca_token_teks(self) -> str | None:
        while not self.__antrian_token:
            baris = sys.stdin.readline()
            if not baris:
                return None
            self.__antrian_token.extend(baris.split())
        return self.__antrian_token.pop(0).strip()

    def __konfirmasi_lanjut_sesi(self) -> bool:
        print("\nLanjut transaksi berikutnya? (1=Ya, 0=Tutup): ", end="")
        status, pilihan = self.__baca_bilangan_bulat()
        return status == self.INPUT_VALID and pilihan == 1

    def __pilih_pelanggan(self) -> Pelanggan | None:
        while True:
            self.tampilkan_daftar_pelanggan()
            print(f"Pilih Nomor Pelanggan (1-{len(self.__daftar_pelanggan)}): ", end="")
            status, pilihan = self.__baca_bilangan_bulat()
            if status == self.INPUT_EOF:
                return None
            if status == self.INPUT_INVALID or pilihan < 1 or pilihan > len(self.__daftar_pelanggan):
                print(f"[GALAT] Pilihan pelanggan tidak valid! Masukkan angka 1-{len(self.__daftar_pelanggan)}.")
                continue
            return self.__daftar_pelanggan[pilihan - 1]

    def __tambah_ke_transaksi_dengan_guard(self, trx: Transaksi, target: Barang, qty: int, prefix_ok: str) -> bool:
        if not target.is_layak_jual():
            print(
                f"[GALAT] Produk [{target.get_nama()}] "
                "tidak layak jual (kedaluwarsa / kemasan rusak berat)!"
            )
            return False
        if not trx.tambah_item(target, qty):
            print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
            return False
        print(
            f"[OK] {prefix_ok}{qty} unit [{target.get_nama()}] "
            f"@ Rp {Barang.format_rupiah(target.hitung_harga_jual())} "
            "berhasil dimasukkan ke keranjang belanja."
        )
        return True

    def __tangani_mode_cepat_satu_unit(self, trx: Transaksi) -> bool:
        print(f"Pilih Nomor Barang Cepat 1 Unit (1-{len(self.__etalase)}): ", end="")
        status, pilihan = self.__baca_bilangan_bulat()
        if status == self.INPUT_EOF:
            return False
        if status == self.INPUT_INVALID or pilihan < 1 or pilihan > len(self.__etalase):
            print(f"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {len(self.__etalase)}.")
            return True
        target = self.__etalase[pilihan - 1]
        if not target.is_layak_jual():
            print(
                f"[GALAT] Produk [{target.get_nama()}] "
                "tidak layak jual (kedaluwarsa / kemasan rusak berat)!"
            )
            return True
        if not trx.tambah_item(target):
            print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
            return True
        print(
            f"[OK] (Overload 1 Unit) 1 unit [{target.get_nama()}] "
            f"@ Rp {Barang.format_rupiah(target.hitung_harga_jual())} "
            "berhasil dimasukkan ke keranjang belanja."
        )
        return True

    def __tangani_mode_scan_sku(self, trx: Transaksi) -> bool:
        print("Masukkan Kode SKU Barang (misal BRG13): ", end="")
        kode_sku = self.__baca_token_teks()
        if kode_sku is None:
            return False
        target = Transaksi.cari_barang_by_kode(kode_sku, self.__etalase)
        if target is None:
            print(f"[GALAT] Kode barang '{kode_sku}' tidak ditemukan di etalase!")
            return True
        if not target.is_layak_jual():
            print(
                f"[GALAT] Produk [{target.get_nama()}] "
                "tidak layak jual (kedaluwarsa / kemasan rusak berat)!"
            )
            return True
        print("Masukkan Kuantitas Beli: ", end="")
        status_qty, qty = self.__baca_bilangan_bulat()
        if status_qty == self.INPUT_EOF:
            return False
        if status_qty == self.INPUT_INVALID or qty <= 0:
            print("[GALAT] Kuantitas harus bilangan bulat positif!")
            return True
        if not trx.tambah_item(kode_sku, qty, self.__etalase):
            print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
            return True
        print(
            f"[OK] (Overload Scan SKU {target.get_kode()}) {qty} unit [{target.get_nama()}] "
            f"@ Rp {Barang.format_rupiah(target.hitung_harga_jual())} "
            "berhasil dimasukkan ke keranjang belanja."
        )
        return True

    # Menampilkan menu strategi promo dan memvalidasi pilihan 1..len(daftar_strategi_promo).
    def __tangani_pilih_strategi_promo(self, trx: Transaksi) -> bool:
        jumlah_promo = len(self.__daftar_strategi_promo)
        while True:
            print()
            print("-" * 82)
            print("PILIH STRATEGI PROMO TRANSAKSI:")
            for i, strategi in enumerate(self.__daftar_strategi_promo, start=1):
                print(f"  {i}. {strategi.get_nama_promo():<18s} - {strategi.get_deskripsi_promo()}")
            print(f"Pilih Strategi Promo (1-{jumlah_promo}): ", end="")
            status, pilihan = self.__baca_bilangan_bulat()
            if status == self.INPUT_EOF:
                return False
            if status == self.INPUT_INVALID:
                print("[GALAT] Pilihan promo harus berupa angka bulat!")
                continue
            if pilihan < 1 or pilihan > jumlah_promo:
                print(f"[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{jumlah_promo}.")
                continue
            dipilih = self.__daftar_strategi_promo[pilihan - 1]
            potongan = trx.terapkan_strategi_promo(dipilih)
            print(
                f"[PROMO] {dipilih.get_nama_promo()} diterapkan: -Rp {Barang.format_rupiah(potongan)}. "
                f"Total setelah promo: Rp {Barang.format_rupiah(trx.hitung_total_setelah_promo())}"
            )
            return True

    def __tangani_redeem_poin_member(self, trx: Transaksi, pelanggan_dipilih: Pelanggan) -> bool:
        if not isinstance(pelanggan_dipilih, PelangganMember):
            return True
        if pelanggan_dipilih.get_poin() < PelangganMember.MIN_REDEEM_POIN:
            return True
        while True:
            print(
                f"\n[REDEEM POIN] Saldo Anda {Barang.format_rupiah(pelanggan_dipilih.get_poin())} poin "
                f"(min {Barang.format_rupiah(PelangganMember.MIN_REDEEM_POIN)} poin, 1 poin = Rp 1). "
                "Masukkan poin ditukar (0 = lewati): ",
                end="",
            )
            status_redeem, jml_poin = self.__baca_bilangan_bulat()
            if status_redeem == self.INPUT_EOF:
                return False
            if status_redeem == self.INPUT_INVALID:
                print("[GALAT] Jumlah poin harus bilangan bulat!")
                continue
            if jml_poin == 0:
                print("[INFO] Penukaran poin dilewati.")
                return True
            if jml_poin < 0:
                print("[GALAT] Jumlah poin tidak boleh negatif!")
                continue
            if jml_poin < PelangganMember.MIN_REDEEM_POIN:
                print(
                    f"[GALAT] Penukaran poin minimal "
                    f"{Barang.format_rupiah(PelangganMember.MIN_REDEEM_POIN)} poin!"
                )
                continue
            if jml_poin > pelanggan_dipilih.get_poin():
                print(
                    f"[GALAT] Saldo poin tidak mencukupi! Saldo tersedia: "
                    f"{Barang.format_rupiah(pelanggan_dipilih.get_poin())} poin."
                )
                continue
            if jml_poin > trx.hitung_total_setelah_promo():
                print(
                    f"[GALAT] Poin ditukar tidak boleh melebihi total setelah promo Rp "
                    f"{Barang.format_rupiah(trx.hitung_total_setelah_promo())}!"
                )
                continue
            potongan = trx.terapkan_redeem_poin(jml_poin)
            print(
                f"[OK] Berhasil menukar {Barang.format_rupiah(jml_poin)} poin "
                f"(-Rp {Barang.format_rupiah(potongan)}). "
                f"Total tagihan akhir: Rp {Barang.format_rupiah(trx.hitung_total_akhir())}"
            )
            return True

    def tampilkan_header_program(self) -> None:
        print("=" * 82)
        print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3D20)")
        print("        PBO ENGINE: INTERFACE & STRATEGY PATTERN (STRATEGI PROMO)")
        print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
        print("=" * 82)
        print(f"Identitas Pengembang : {self.NAMA_PENGEMBANG}")
        print("-" * 82)
        print("Identitas Mahasiswa  :")
        print(f"Nama          : {self.nama_mahasiswa}")
        print(f"NPM           : {self.npm_mahasiswa}")
        print(f"Kelas         : {self.kelas_mahasiswa}")
        print(f"Versi Program : {self.VERSI_PROGRAM}")
        print("-" * 82)

    def tampilkan_footer_program(self) -> None:
        print("=" * 82)
        print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        print("         Program Kasir 3d20 Selesai Dieksekusi dengan Bersih & Tertib.")
        print(f"Pengembang : {self.NAMA_PENGEMBANG}")
        print(f"Mahasiswa  : {self.nama_mahasiswa} | NPM: {self.npm_mahasiswa} | Kelas: {self.kelas_mahasiswa}")
        print(f"Versi Program : {self.VERSI_PROGRAM}")
        print("=" * 82)

    def tampilkan_detail_katalog(self) -> None:
        print("\nINSPEKSI DETAIL SUBCLASS (EVALUASI POLIMORFIK LAYAK JUAL & DISKON):")
        print("-" * 82)
        for b in self.__etalase:
            b.tampilkan_detail()
            print("-" * 82)

    def tampilkan_daftar_pelanggan(self) -> None:
        print("\nDAFTAR PELANGGAN TERDAFTAR:")
        print("-" * 69)
        print("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |")
        print("-" * 69)
        for i, p in enumerate(self.__daftar_pelanggan, start=1):
            print(f"| {i:2d} ", end="")
            p.tampilkan_info()
        print("-" * 69)

    def tampilkan_tabel_etalase(self) -> None:
        print("\nDAFTAR ETALASE PRODUK TOKO (HARGA & KELAYAKAN JUAL DINAMIS):")
        print("-" * 118)
        print("| No | Kode   | Nama Produk                                  | Subclass          | Harga Jual   | Stok | Status      |")
        print("-" * 118)
        for i, b in enumerate(self.__etalase, start=1):
            b.tampilkan_baris(i)
        print("-" * 118)

    def proses_satu_pelanggan(self, no_urut_transaksi: int) -> int:
        print(f"\n>>> MEMULAI TRANSAKSI KONSUMEN #{no_urut_transaksi} <<<")
        pelanggan = self.__pilih_pelanggan()
        if pelanggan is None:
            return 0
        print(f"[INFO] Melayani: {pelanggan.get_ringkasan_status()}")

        trx = Transaksi(self.__buat_nomor_transaksi(no_urut_transaksi), pelanggan)

        while True:
            self.tampilkan_tabel_etalase()
            print(
                f"Pilih Nomor Barang (1-{len(self.__etalase)}), [9] Cepat 1 Unit, [8] Scan SKU, atau [0] Selesai: ",
                end="",
            )
            status_pil, pilihan = self.__baca_bilangan_bulat()
            if status_pil == self.INPUT_EOF:
                return 0
            if status_pil == self.INPUT_INVALID:
                print("[GALAT] Pilihan tidak valid! Masukkan angka bulat.")
                continue
            if pilihan == 0:
                if trx.is_keranjang_kosong():
                    print("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.")
                    continue
                break
            if pilihan == 9:
                if not self.__tangani_mode_cepat_satu_unit(trx):
                    return 0
                continue
            if pilihan == 8:
                if not self.__tangani_mode_scan_sku(trx):
                    return 0
                continue
            if pilihan < 1 or pilihan > len(self.__etalase):
                print(f"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {len(self.__etalase)}.")
                continue

            target = self.__etalase[pilihan - 1]
            if not target.is_layak_jual():
                print(
                    f"[GALAT] Produk [{target.get_nama()}] "
                    "tidak layak jual (kedaluwarsa / kemasan rusak berat)!"
                )
                continue

            print(f"Masukkan Kuantitas Beli untuk [{target.get_nama()}]: ", end="")
            status_qty, qty = self.__baca_bilangan_bulat()
            if status_qty == self.INPUT_EOF:
                return 0
            if status_qty == self.INPUT_INVALID or qty <= 0:
                print("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            self.__tambah_ke_transaksi_dengan_guard(trx, target, qty, "")

        trx.cetak_ringkasan_keranjang()

        if not self.__tangani_pilih_strategi_promo(trx):
            return 0

        if not self.__tangani_redeem_poin_member(trx, pelanggan):
            return 0

        while True:
            print("\nMasukkan Uang Tunai Pembayaran (Rp): ", end="")
            status_bayar, bayar = self.__baca_bilangan_bulat()
            if status_bayar == self.INPUT_EOF:
                return 0
            if status_bayar == self.INPUT_INVALID:
                print("[GALAT] Nominal pembayaran tidak valid! Masukkan angka bulat.")
                continue
            if bayar < 0:
                print("[PERINGATAN] Uang kurang! Nominal pembayaran tidak boleh negatif.")
                continue
            trx.set_uang_bayar(bayar)
            if trx.is_pembayaran_cukup():
                break
            kekurangan = trx.hitung_total_akhir() - trx.get_uang_bayar()
            print(f"[PERINGATAN] Uang kurang sebesar Rp {Barang.format_rupiah(kekurangan)}! Silakan bayar pas atau lebih.")

        trx.proses_pelunasan()
        trx.cetak_struk()
        trx.ekspor_nota_berkas(f"struk_{trx.get_no_transaksi()}.txt")
        return trx.hitung_total_akhir()

    def tampilkan_rekapitulasi_shift(self) -> None:
        print()
        print("=" * 82)
        print("       LAPORAN REKAPITULASI SHIFT KASIR, AUDIT STOK & SALDO POIN PELANGGAN")
        print("=" * 82)
        print(f"Total Pelanggan Terlayani : {self.__total_pelanggan_terlayani} Orang")
        print(f"Total Omset Penjualan     : Rp {Barang.format_rupiah(self.__total_omset_shift)}")
        print("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        print("-" * 95)
        print("| No | Kode   | Nama Produk                                  | Kategori           | Sisa Stok |")
        print("-" * 95)
        for i, b in enumerate(self.__etalase, start=1):
            print(f"| {i:2d} | {b.get_kode():<6s} | {b.get_nama():<44s} | {b.get_kategori():<18s} | {b.get_stok():9d} |")
        print("-" * 95)
        self.tampilkan_daftar_pelanggan()

    def jalankan_shift(self) -> None:
        self.tampilkan_header_program()
        self.tampilkan_detail_katalog()
        while True:
            self.__total_pelanggan_terlayani += 1
            self.__total_omset_shift += self.proses_satu_pelanggan(self.__total_pelanggan_terlayani)
            if not self.__konfirmasi_lanjut_sesi():
                break
        self.tampilkan_rekapitulasi_shift()
        self.tampilkan_footer_program()


if __name__ == "__main__":
    kasir = Kasir("TRX261201-")
    kasir.jalankan_shift()


# endregion

# region LAMPIRAN CATATAN TEKNIS (DEEP-DIVE APPENDIX)
"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3d20 PYTHON
============================================================================
1. Rangkuman Alur Eksekusi Program (Versi 3d20):
   a. `Kasir` menginisialisasi 4 produk baseline (`BRG13`, `BRG06`, `BRG17`,
      `BRG12`), 3 pelanggan, serta daftar 4 objek `StrategiPromo`.
   b. Pada setiap sesi transaksi: kasir memilih pelanggan, mengisi keranjang
      belanja (via nomor urut, mode cepat 1 unit `[9]`, atau scan SKU `[8]`),
      lalu memilih strategi promo (`[1]-[4]`) setelah checkout item (`0`).
   c. `Transaksi.terapkan_strategi_promo(...)` memanggil method kontrak
      `hitung_potongan_promo(daftar_item, total_tagihan)` secara polimorfik.
   d. Jika pelanggan adalah `PelangganMember` dengan saldo >= 1.000 poin,
      redeem poin divalidasi maksimal sebesar `hitung_total_setelah_promo()`.
   e. Pelunasan mengurangi stok, menambah poin member dari `hitung_total_akhir()`,
      mencetak struk ke terminal, dan mengekspor nota resmi `struk_*.txt`.

2. Catatan Teknis & Pembeda Bahasa (`StrategiPromo` Python vs Java/C++):
   - Di Java, `interface` dideklarasikan khusus dengan kata kunci `interface`
     dan diimplementasikan memakai `implements`.
   - Di C++, interface direpresentasikan oleh *pure virtual class* (semua
     method `virtual ... = 0;`) dan diwarisi memakai `: public StrategiPromo`.
   - Di Python, kontrak interface direpresentasikan oleh kelas turunan
     `abc.ABC` yang seluruh method-nya berdekorator `@abstractmethod` tanpa
     state atribut pada kelas kontrak.
   - *Strategy Pattern & Open-Closed Principle (OCP)*: `Transaksi` tidak
     perlu diubah setiap kali ada event promo baru, karena `Transaksi` hanya
     bergantung pada abstraksi `StrategiPromo` (*Loose Coupling*).

3. Potensi Kesalahan Pemula (Common Pitfalls):
   - Lupa mewarisi `ABC` pada kelas kontrak `StrategiPromo` -> Python tidak
     akan memblokir instansiasi langsung ataupun kelas anak yang lupa mengisi
     method kontrak.
   - Membandingkan string kategori dengan case-sensitive (`kategori == "Minuman"`)
     tanpa normalisasi -> berisiko gagal saat input/data berbeda huruf besar-kecil.
   - Membiarkan potongan promo melebihi `total_tagihan` atau mengizinkan
     redeem poin melebihi `hitung_total_setelah_promo()` sehingga tagihan negatif.
============================================================================
"""
# endregion
