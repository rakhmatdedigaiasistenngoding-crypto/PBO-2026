# region HEADER & EDUKASI VERSI 3d30
"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3d30 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3d30.py
Versi Program : Versi 3d30 (Multiple Interfaces: implements Diskonable, Cetakable)

Deskripsi & Evolusi dari Versi 3d10 & 3d20 ke Versi 3d30:
Di Python, sebuah class bisa mewarisi beberapa kelas abstrak (ABC) sekaligus
(*Multiple Inheritance*), sehingga kita dapat memodelkan Multiple Interfaces
seperti `implements Diskonable, Cetakable` di Java secara bersih dan idiomatik:
1. Kontrak `Diskonable(ABC)`:
   - Kontrak untuk entitas yang memiliki besaran potongan dan harga akhir:
     `hitung_nominal_diskon()`, `hitung_harga_setelah_diskon()`,
     `get_label_diskon()`.
2. Kontrak `Cetakable(ABC)`:
   - Kontrak untuk entitas lintas hierarki yang dapat memformat ringkasan teks
     dirinya dan mencetak ke layar: `format_teks_cetak()`, `cetak_ke_konsol()`.
3. Multiple Interfaces pada Entitas Inti:
   - `class Barang(Diskonable, Cetakable, ABC)` (tetap abstrak dengan 5
     `@abstractmethod` dari 3d10)
   - `class Pelanggan(Cetakable, ABC)`
   - `class ItemBelanja(Cetakable)`
   - `class Transaksi(Diskonable, Cetakable)`
     (`hitung_nominal_diskon()` = `potongan_promo + potongan_poin`;
      `hitung_harga_setelah_diskon()` = `hitung_total_akhir()`).
4. Polimorfisme Berbasis Interface pada `Kasir`:
   - `cetak_dokumen_cetakable(objek_cetak: Cetakable)` menerima beragam objek
     lintas hierarki (`Barang`, `Pelanggan`, `ItemBelanja`, `Transaksi`).
   - `hitung_total_potensi_diskon_etalase()` mengaudit koleksi bertipe
     `Diskonable`.
   - `riwayat_transaksi: list[Transaksi]` menyimpan histori faktur sepanjang shift.
5. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
   - BRG07 : Teh Celup Melati Kotak 25s (BarangKonsumsi, DISKON 20%)
   - BRG18 : Deterjen Bubuk Konsentrat 800 g (BarangRumahTangga, LAYAK)
   - BRG05 : Telur Ayam Broiler Negeri 1 kg (BarangKonsumsi, LAYAK)
   - BRG16 : Sampo Rambut Anti Ketombe Botol 160 ml (BarangRumahTangga, TIDAK LAYAK)

Catatan Komparasi C++ & Java (Aturan 13):
- Di Java, `extends` dibatasi tunggal sedangkan `implements Diskonable, Cetakable`
  boleh jamak. Di C++, dipakai multiple inheritance dari pure-virtual class
  (`: public Diskonable, public Cetakable`).
- Di Python, `class Transaksi(Diskonable, Cetakable)` menggunakan mekanisme
  MRO (*Method Resolution Order* C3 Linearization) yang aman untuk banyak ABC
  kontrak tanpa state.

Standar Penamaan Internasional (PEP 8):
- Interface / Class : PascalCase (`Diskonable`, `Cetakable`, `StrategiPromo`)
- Method / Variabel : snake_case (`hitung_nominal_diskon`, `format_teks_cetak`)
- Konstanta         : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `TANGGAL_REFERENSI`)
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

# region KONTRAK INTERFACE CAPABILITY & STRATEGY (3d20 + 3d30)


class Diskonable(ABC):
    """Kontrak entitas yang memiliki perhitungan nominal diskon (ISP)."""

    @abstractmethod
    def hitung_nominal_diskon(self) -> int:
        ...

    @abstractmethod
    def hitung_harga_setelah_diskon(self) -> int:
        ...

    @abstractmethod
    def get_label_diskon(self) -> str:
        ...


class Cetakable(ABC):
    """Kontrak entitas lintas hierarki yang dapat diformat & dicetak ke konsol."""

    @abstractmethod
    def format_teks_cetak(self) -> str:
        ...

    @abstractmethod
    def cetak_ke_konsol(self) -> None:
        ...


class StrategiPromo(ABC):
    """Kontrak Strategy Pattern dari Versi 3d20 agar aturan promo fleksibel."""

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
    def get_nama_promo(self) -> str:
        return "Promo Jumat Berkah"

    def get_deskripsi_promo(self) -> str:
        return "Diskon ekstra 10% kategori Sembako/Minuman (min Rp 30.000)"

    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        if daftar_item is None or total_tagihan < 30000:
            return 0
        subtotal_eligible = 0
        for item in daftar_item:
            if item is None or item.get_barang() is None:
                continue
            kategori = item.get_barang().get_kategori()
            if kategori.lower() in ("sembako", "minuman"):
                subtotal_eligible += item.hitung_subtotal()
        return min(total_tagihan, (subtotal_eligible * 10) // 100)


class PromoHariRaya(StrategiPromo):
    def get_nama_promo(self) -> str:
        return "Promo Hari Raya"

    def get_deskripsi_promo(self) -> str:
        return "Potongan langsung Rp 10.000 (min belanja Rp 75.000)"

    def hitung_potongan_promo(self, daftar_item: list[ItemBelanja], total_tagihan: int) -> int:
        if total_tagihan >= 75000:
            return min(total_tagihan, 10000)
        return 0


class PromoBundling(StrategiPromo):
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
            if item is None or item.get_barang() is None:
                continue
            kode = item.get_barang().get_kode().upper()
            qty_per_sku[kode] = qty_per_sku.get(kode, 0) + item.get_kuantitas()
        total_potongan = 0
        for qty in qty_per_sku.values():
            if qty >= 3:
                total_potongan += (qty // 3) * 2500
        return min(total_tagihan, total_potongan)


# endregion

# region HIERARKI 1: ABSTRACT BARANG IMPLEMENTS DISKONABLE, CETAKABLE


class Barang(Diskonable, Cetakable, ABC):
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

    # Kontrak abstract method dari 3d10 yang wajib di-override tiap subclass.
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

    # Implementasi kontrak interface Diskonable pada induk abstrak Barang.
    def hitung_nominal_diskon(self) -> int:
        return max(0, self._harga - self.hitung_harga_jual())

    def hitung_harga_setelah_diskon(self) -> int:
        return self.hitung_harga_jual()

    def get_label_diskon(self) -> str:
        return self.get_label_status_jual()

    # Implementasi kontrak interface Cetakable pada induk abstrak Barang.
    def format_teks_cetak(self) -> str:
        return (
            f"[{self._kode}] {self._nama}"
            f" | Harga Jual: Rp {self.format_rupiah(self.hitung_harga_jual())}"
            f" | Stok: {self._stok}"
            f" | Status: {self.get_label_status_jual()}"
        )

    def cetak_ke_konsol(self) -> None:
        self.tampilkan_detail()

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
        print(
            f"Harga Normal    : Rp {self.format_rupiah(self._harga)} "
            f"| Harga Jual: Rp {self.format_rupiah(self.hitung_harga_jual())} "
            f"| Stok: {self._stok}"
        )
        print(
            f"Tgl. Kadaluarsa : {self.__tanggal_kadaluarsa} "
            f"| Status Jual: {self.get_label_status_jual()} "
            f"| Diskonable: -Rp {self.format_rupiah(self.hitung_nominal_diskon())}"
        )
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
        print(
            f"Harga Normal    : Rp {self.format_rupiah(self._harga)} "
            f"| Harga Jual: Rp {self.format_rupiah(self.hitung_harga_jual())} "
            f"| Stok: {self._stok}"
        )
        print(
            f"Kondisi Kemasan : {self.__kondisi_kemasan} "
            f"| Status Jual: {self.get_label_status_jual()} "
            f"| Diskonable: -Rp {self.format_rupiah(self.hitung_nominal_diskon())}"
        )
        if self.__kondisi_kemasan == "RUSAK_RINGAN":
            print("[PROMO] Kemasan rusak ringan: otomatis diskon 15%!")
        elif self.__kondisi_kemasan == "RUSAK_BERAT":
            print("[DITOLAK] Kemasan rusak berat, dilarang dijual!")


# endregion

# region HIERARKI 2: ABSTRACT PELANGGAN IMPLEMENTS CETAKABLE


class Pelanggan(Cetakable, ABC):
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

    # Implementasi interface Cetakable pada Pelanggan.
    def format_teks_cetak(self) -> str:
        return self.get_ringkasan_status()

    def cetak_ke_konsol(self) -> None:
        self.tampilkan_info()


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

# region ITEMBELANJA (CETAKABLE), TRANSAKSI (DISKONABLE, CETAKABLE) & KASIR CONTROLLER


class ItemBelanja(Cetakable):
    def __init__(self, barang: Barang, kuantitas: int) -> None:
        self.__barang = barang
        self.__kuantitas = max(1, kuantitas)

    def get_barang(self) -> Barang: return self.__barang
    def get_kuantitas(self) -> int: return self.__kuantitas

    def hitung_subtotal(self) -> int:
        return 0 if self.__barang is None else self.__barang.hitung_harga_jual() * self.__kuantitas

    def format_teks_cetak(self) -> str:
        if self.__barang is None:
            return "-"
        return (
            f"{self.__barang.get_nama()} x {self.__kuantitas} "
            f"= Rp {Barang.format_rupiah(self.hitung_subtotal())}"
        )

    def cetak_ke_konsol(self) -> None:
        print(self.format_teks_cetak())

    def tampilkan_baris_item(self, no_urut: int) -> None:
        if self.__barang is None:
            return
        print(
            f"{no_urut}. {self.__barang.get_nama():<42s} x {self.__kuantitas:3d} "
            f"@ Rp {Barang.format_rupiah(self.__barang.hitung_harga_jual()):>7s} "
            f"= Rp {Barang.format_rupiah(self.hitung_subtotal()):>9s}"
        )


class Transaksi(Diskonable, Cetakable):
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3d30"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    def __init__(self, no_transaksi: str, pelanggan: Pelanggan) -> None:
        self.__no_transaksi = no_transaksi
        self.__pelanggan = pelanggan
        self.__daftar_item: list[ItemBelanja] = []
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
        ]
        if self.__potongan_promo > 0:
            baris.append(
                f"Promo ({self.__strategi_promo.get_nama_promo()}): -Rp "
                f"{Barang.format_rupiah(self.__potongan_promo)}"
            )
        else:
            baris.append(f"Promo ({self.__strategi_promo.get_nama_promo()}): Rp 0")
        if self.__poin_ditukar > 0:
            baris.append(
                f"Redeem Poin ({self.__poin_ditukar} pt) : -Rp {Barang.format_rupiah(self.__potongan_poin)}"
            )
        baris.extend([
            f"Total Diskon Faktur   : -Rp {Barang.format_rupiah(self.hitung_nominal_diskon())} "
            f"[{self.get_label_diskon()}]",
            f"Total Tagihan Akhir   : Rp {Barang.format_rupiah(self.hitung_total_akhir())}",
            f"Uang Dibayar          : Rp {Barang.format_rupiah(self.__uang_bayar)}",
            f"Uang Kembalian        : Rp {Barang.format_rupiah(self.hitung_kembalian())}",
            f"Poin Transaksi Ini    : +{Barang.format_rupiah(self.__poin_didapat)} poin",
        ])
        if self.__pelanggan is not None:
            baris.append(f"Status Pelanggan      : {self.__pelanggan.get_ringkasan_status()}")
        return baris

    def get_no_transaksi(self) -> str: return self.__no_transaksi
    def get_pelanggan(self) -> Pelanggan: return self.__pelanggan
    def get_strategi_promo(self) -> StrategiPromo: return self.__strategi_promo
    def get_potongan_promo(self) -> int: return self.__potongan_promo
    def get_poin_ditukar(self) -> int: return self.__poin_ditukar
    def get_potongan_poin(self) -> int: return self.__potongan_poin
    def get_uang_bayar(self) -> int: return self.__uang_bayar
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
        if barang_atau_kode is None or qty <= 0 or not barang_atau_kode.is_layak_jual():
            return False
        total_qty = qty + self.hitung_qty_di_keranjang(barang_atau_kode)
        if not barang_atau_kode.is_stok_cukup(total_qty):
            return False
        self.__daftar_item.append(ItemBelanja(barang_atau_kode, qty))
        return True

    def hitung_total_tagihan(self) -> int:
        return sum(item.hitung_subtotal() for item in self.__daftar_item)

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

    # Implementasi kontrak Multiple Interface 1: Diskonable.
    def hitung_nominal_diskon(self) -> int:
        return self.__potongan_promo + self.__potongan_poin

    def hitung_harga_setelah_diskon(self) -> int:
        return self.hitung_total_akhir()

    def get_label_diskon(self) -> str:
        if self.hitung_nominal_diskon() == 0:
            return "NORMAL"
        if self.__potongan_promo > 0 and self.__potongan_poin > 0:
            return f"{self.__strategi_promo.get_nama_promo()} + Redeem {self.__poin_ditukar} poin"
        if self.__potongan_promo > 0:
            return self.__strategi_promo.get_nama_promo()
        return f"Redeem {self.__poin_ditukar} poin"

    # Implementasi kontrak Multiple Interface 2: Cetakable.
    def format_teks_cetak(self) -> str:
        nama_plg = self.__pelanggan.get_nama_pelanggan() if self.__pelanggan is not None else "-"
        return (
            f"[{self.__no_transaksi}] {nama_plg}"
            f" | Akhir: Rp {Barang.format_rupiah(self.hitung_total_akhir())}"
            f" | Diskon: Rp {Barang.format_rupiah(self.hitung_nominal_diskon())}"
            f" ({self.get_label_diskon()})"
        )

    def cetak_ke_konsol(self) -> None:
        self.cetak_struk()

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
                    f"(Multiple Interfaces: Diskonable & Cetakable)\n"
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
    VERSI_PROGRAM = "Versi 3d30"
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
        self.__daftar_promo: list[StrategiPromo] = []
        self.__riwayat_transaksi: list[Transaksi] = []
        self.__total_pelanggan_terlayani = 0
        self.__total_omset_shift = 0
        self.__antrian_token: list[str] = []
        self.__inisialisasi_katalog()
        self.__inisialisasi_pelanggan()
        self.__inisialisasi_promo()

    # 4 produk baseline Versi 3d30: Diskon 20%, Layak (Rumah Tangga), Layak (Konsumsi), & Rusak Berat.
    def __inisialisasi_katalog(self) -> None:
        self.__etalase = [
            BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "08-12-2026"),
            BarangRumahTangga("BRG18", "Deterjen Bubuk Konsentrat 800 g", "Perlengkapan Rumah", 19500, 35, "BAIK"),
            BarangKonsumsi("BRG05", "Telur Ayam Broiler Negeri 1 kg", "Sembako", 28000, 50, "15-08-2027"),
            BarangRumahTangga("BRG16", "Sampo Rambut Anti Ketombe Botol 160 ml", "Perlengkapan Mandi", 24000, 25, "RUSAK_BERAT"),
        ]

    def __inisialisasi_pelanggan(self) -> None:
        self.__daftar_pelanggan = [
            PelangganReguler("PLG-01", "Ibu Sari"),
            PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
            PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
        ]

    def __inisialisasi_promo(self) -> None:
        self.__daftar_promo = [
            PromoNormal(),
            PromoJumatBerkah(),
            PromoHariRaya(),
            PromoBundling(),
        ]

    # Polymorphic Helper Method: menerima objek apa pun yang menandatangani Cetakable.
    def cetak_dokumen_cetakable(self, objek_cetak: Cetakable | None) -> None:
        if objek_cetak is not None:
            objek_cetak.cetak_ke_konsol()

    # Iterasi kontrak Diskonable untuk mengaudit total potensi potongan harga etalase per unit.
    def hitung_total_potensi_diskon_etalase(self) -> int:
        total_potensi = 0
        for item_diskon in self.__etalase:
            if isinstance(item_diskon, Diskonable):
                total_potensi += item_diskon.hitung_nominal_diskon()
        return total_potensi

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
        self.__tambah_ke_transaksi_dengan_guard(trx, target, 1, "(Cepat 1 Unit) ")
        return True

    def __tangani_mode_scan_sku(self, trx: Transaksi) -> bool:
        print("Masukkan Kode SKU Barang (misal BRG07): ", end="")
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
        self.__tambah_ke_transaksi_dengan_guard(trx, target, qty, f"(Scan SKU {target.get_kode()}) ")
        return True

    def __tangani_pemilihan_strategi_promo(self, trx: Transaksi) -> bool:
        jumlah_promo = len(self.__daftar_promo)
        while True:
            print()
            print("-" * 82)
            print("PILIH STRATEGI PROMO TRANSAKSI:")
            for i, p in enumerate(self.__daftar_promo, start=1):
                print(f"  {i}. {p.get_nama_promo():<19s} - {p.get_deskripsi_promo()}")
            print(f"Pilih Strategi Promo (1-{jumlah_promo}): ", end="")
            status_promo, pilihan = self.__baca_bilangan_bulat()
            if status_promo == self.INPUT_EOF:
                return False
            if status_promo == self.INPUT_INVALID or pilihan < 1 or pilihan > jumlah_promo:
                print(f"[GALAT] Pilihan promo tidak valid! Masukkan angka 1-{jumlah_promo}.")
                continue
            dipilih = self.__daftar_promo[pilihan - 1]
            potongan = trx.terapkan_strategi_promo(dipilih)
            print(
                f"[PROMO] {dipilih.get_nama_promo()} diterapkan: -Rp {Barang.format_rupiah(potongan)}. "
                f"Total setelah promo: Rp {Barang.format_rupiah(trx.hitung_total_setelah_promo())}"
            )
            return True

    def __tangani_redeem_poin_member(self, trx: Transaksi, pelanggan_dipilih: Pelanggan) -> bool:
        if not isinstance(pelanggan_dipilih, PelangganMember):
            return True
        if pelanggan_dipilih.get_poin() < PelangganMember.MIN_REDEEM_POIN or trx.hitung_total_setelah_promo() <= 0:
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
                    f"[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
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
        print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3d30)")
        print("      PBO ENGINE: MULTIPLE INTERFACES (IMPLEMENTS DISKONABLE, CETAKABLE)")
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
        print("         Program Kasir 3d30 Selesai Dieksekusi dengan Bersih & Tertib.")
        print(f"Pengembang : {self.NAMA_PENGEMBANG}")
        print(f"Mahasiswa  : {self.nama_mahasiswa} | NPM: {self.npm_mahasiswa} | Kelas: {self.kelas_mahasiswa}")
        print(f"Versi Program : {self.VERSI_PROGRAM}")
        print("=" * 82)

    def tampilkan_detail_katalog(self) -> None:
        print("\nINSPEKSI DETAIL KATALOG VIA INTERFACE CETAKABLE & DISKONABLE:")
        print("-" * 82)
        for b in self.__etalase:
            self.cetak_dokumen_cetakable(b)
            print(f"Ringkasan Cetak : {b.format_teks_cetak()}")
            print("-" * 82)
        print(
            "[AUDIT DISKONABLE] Total Potensi Diskon Unit Etalase : Rp "
            f"{Barang.format_rupiah(self.hitung_total_potensi_diskon_etalase())}"
        )

    def tampilkan_daftar_pelanggan(self) -> None:
        print("\nDAFTAR PELANGGAN TERDAFTAR:")
        print("-" * 69)
        print("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |")
        print("-" * 69)
        for i, p in enumerate(self.__daftar_pelanggan, start=1):
            print(f"| {i:2d} ", end="")
            self.cetak_dokumen_cetakable(p)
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
        print(f"[INFO] Melayani: {pelanggan.format_teks_cetak()}")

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

        if not self.__tangani_pemilihan_strategi_promo(trx):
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
        self.__riwayat_transaksi.append(trx)
        self.cetak_dokumen_cetakable(trx)
        trx.ekspor_nota_berkas(f"struk_{trx.get_no_transaksi()}.txt")
        return trx.hitung_total_akhir()

    def tampilkan_rekapitulasi_shift(self) -> None:
        print()
        print("=" * 82)
        print("   LAPORAN REKAPITULASI SHIFT KASIR, AUDIT DISKONABLE & CETAKABLE")
        print("=" * 82)
        print(f"Total Pelanggan Terlayani : {self.__total_pelanggan_terlayani} Orang")
        print(f"Total Omset Penjualan     : Rp {Barang.format_rupiah(self.__total_omset_shift)}")

        print("\nRINGKASAN RIWAYAT TRANSAKSI (VIA CETAKABLE & DISKONABLE):")
        total_diskon_shift = 0
        for t in self.__riwayat_transaksi:
            print(f" - {t.format_teks_cetak()}")
            total_diskon_shift += t.hitung_nominal_diskon()
        print(f"Total Diskon Transaksi Shift   : Rp {Barang.format_rupiah(total_diskon_shift)}")
        print(
            "Potensi Diskon Unit Etalase    : Rp "
            f"{Barang.format_rupiah(self.hitung_total_potensi_diskon_etalase())}"
        )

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
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3d30 PYTHON
============================================================================
1. Multiple Interfaces di Python (Multiple ABC Inheritance):
   - Python mendukung pewarisan jamak secara native sehingga sebuah class
     dapat menandatangani dua kontrak ABC sekaligus:
     `class Barang(Diskonable, Cetakable, ABC)` dan
     `class Transaksi(Diskonable, Cetakable)`.
   - Jika satu saja `@abstractmethod` dari `Diskonable` atau `Cetakable` lupa
     diimplementasikan, Python otomatis melempar `TypeError` saat instansiasi.

2. Interface Segregation Principle (ISP):
   - `Pelanggan` dan `ItemBelanja` tidak memiliki diskon produk, maka cukup
     mewarisi `Cetakable` tanpa dipaksa mengisi method milik `Diskonable`.
   - `Barang` dan `Transaksi` membutuhkan kedua kemampuan tersebut, sehingga
     keduanya menandatangani `Diskonable` sekaligus `Cetakable`.

3. Polimorfisme Lintas Hierarki via Parameter Interface:
   - `Kasir.cetak_dokumen_cetakable(objek_cetak: Cetakable)` mampu memproses
     `Barang`, `Pelanggan`, `ItemBelanja`, maupun `Transaksi` secara seragam.
   - `Kasir.hitung_total_potensi_diskon_etalase()` mengaudit seluruh objek
     etalase melalui kontrak `Diskonable`.

4. Potensi Kesalahan Pemula (Common Pitfalls):
   - Menulis urutan base class yang memicu konflik MRO saat mencampur banyak
     kelas konkret; pastikan kontrak interface (`Diskonable`, `Cetakable`) murni
     tanpa state atribut (`__init__`).
   - Lupa menjumlahkan `potongan_promo + potongan_poin` di
     `Transaksi.hitung_nominal_diskon()`.
============================================================================
"""
# endregion
