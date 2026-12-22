# region HEADER & DOKUMENTASI VERSI 3f20
"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3f20 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3f20.py
Versi Program : Versi 3f20 (Robust Exception Handling: Custom Exception Hierarchy)

Deskripsi & Evolusi dari Versi 3e20 & 3f10 ke Versi 3f20:
Pada Versi 3e20 dan 3f10, kita sudah memisahkan persistensi ke Repository/DAO
CSV serta melindungi input angka dan pembacaan berkas memakai try-except-finally
bawaan Python (`ValueError`, `OSError`). Namun pesan galat bawaan bahasa tidak
memahami aturan bisnis toko ritel: ketika stok kurang, barang kedaluwarsa, poin
kurang, atau uang bayar kurang, metode bisnis sebelumnya hanya mengembalikan
`False` atau `0` tanpa konteks angka yang terstruktur.
Pada Versi 3f20, kita membangun Hierarki Custom Exception Domain:
1. Induk Hierarki:
   - `class KasirException(Exception)`
2. 4 Subclass Konkret Pembawa Konteks Domain:
   - `StokTidakCukupException`       (kode_barang, diminta, stok_tersedia)
   - `BarangTidakLayakJualException` (kode_barang, status_kelayakan)
   - `PoinTidakCukupException`       (poin_diminta, saldo_tersedia)
   - `PembayaranKurangException`     (tagihan_akhir, uang_dibayar, get_kekurangan())
3. Pemisahan Tanggung Jawab (Raise di Domain, Multi-Except di `Kasir`):
   - `Transaksi.tambah_item(...)` melempar `BarangTidakLayakJualException` / `StokTidakCukupException`
   - `PelangganMember.redeem_poin(...)` melempar `PoinTidakCukupException`
   - `Transaksi.proses_pelunasan(uang_dibayar)` melempar `PembayaranKurangException`
   - Controller `Kasir` menangkap tiap subclass spesifik lalu mencetak format
     konsisten `[GALAT-<NamaException>] <pesan>`.
4. Katalog Baseline 4 Produk Lintas Subclass (tanggal referensi: 01-12-2026):
   - BRG06 : Kopi Bubuk Robusta Lampung 250 g (BarangKonsumsi, DISKON 20%)
   - BRG15 : Sabun Mandi Batang 85 g (BarangRumahTangga, DISKON 15%)
   - BRG03 : Gula Pasir Kristal Putih 1 kg (BarangKonsumsi, LAYAK)
   - BRG12 : Mie Instan Goreng Spesial 85 g (BarangKonsumsi, TIDAK LAYAK)

Analogi Singkat Mahasiswa (Biar Langsung Kebayang):
- Bayangkan kamu lagi bayar QRIS di aplikasi m-banking atau pesan ojol.
  Kalau aplikasi cuma menampilkan "Terjadi Kesalahan Sistem", kamu pasti bingung
  salahnya di mana. Sebaliknya, kode error spesifik seperti "Saldo Kurang
  Rp 15.200" atau "Poin Belum Mencapai Minimum 1.000" bikin masalahnya langsung
  jelas! Itulah fungsi Custom Exception (`KasirException` dan 4 subclass-nya).
- Kenapa `raise` ditaruh di Domain (`Transaksi` / `PelangganMember`), sedangkan
  `except` ditaruh di Controller (`Kasir`)? Biar tugasnya rapi: lapisan bisnis
  fokus menjaga aturan, sedangkan `Kasir` fokus menampilkan pesan galat dan
  meminta input ulang tanpa bikin program crash.

Standar Penamaan Internasional (PEP 8):
- Exception / Class : PascalCase dengan akhiran `Exception`
  (`KasirException`, `StokTidakCukupException`, `BarangTidakLayakJualException`).
- Method / Variabel : snake_case (`proses_pelunasan`, `get_kekurangan`).
- Konstanta         : UPPER_SNAKE_CASE (`MIN_REDEEM_POIN`, `HEADER_CSV`).

Komparasi Singkat dengan C++ & Java (Aturan 13):
- Di Java, `KasirException extends Exception` adalah *Checked Exception* yang
  memaksa `throws` pada method domain.
- Di C++ (`std::runtime_error`) dan Python (`Exception`), seluruh exception
  bersifat *unchecked*, tetapi kita tetap mendokumentasikan & menangkap tiap
  subclass secara eksplisit di `Kasir` menggunakan blok `try / except / finally`.
============================================================================
"""
# endregion

from __future__ import annotations

from abc import ABC, abstractmethod
from datetime import date, datetime
from pathlib import Path
import sys


# ============================================================================
# MULAI LOGIKA PROGRAM UTAMA
# ============================================================================

# region HIERARKI CUSTOM EXCEPTION DOMAIN KASIR (3f20)


class KasirException(Exception):
    """Kelas induk exception untuk seluruh pelanggaran aturan bisnis kasir."""

    def __init__(self, pesan: str) -> None:
        super().__init__(pesan)
        self._pesan = pesan

    def get_pesan(self) -> str:
        return self._pesan


class StokTidakCukupException(KasirException):
    """Dilempar saat kuantitas belanja melebihi sisa stok produk yang tersedia."""

    def __init__(self, kode_barang: str, diminta: int, stok_tersedia: int, pesan: str) -> None:
        super().__init__(pesan)
        self._kode_barang = kode_barang
        self._diminta = diminta
        self._stok_tersedia = stok_tersedia

    def get_kode_barang(self) -> str: return self._kode_barang
    def get_diminta(self) -> int: return self._diminta
    def get_stok_tersedia(self) -> int: return self._stok_tersedia


class BarangTidakLayakJualException(KasirException):
    """Dilempar saat produk kedaluwarsa, rusak berat, atau stok nol."""

    def __init__(self, kode_barang: str, status_kelayakan: str, pesan: str) -> None:
        super().__init__(pesan)
        self._kode_barang = kode_barang
        self._status_kelayakan = status_kelayakan

    def get_kode_barang(self) -> str: return self._kode_barang
    def get_status_kelayakan(self) -> str: return self._status_kelayakan


class PoinTidakCukupException(KasirException):
    """Dilempar saat penukaran poin di bawah batas minimum atau melebihi saldo."""

    def __init__(self, poin_diminta: int, saldo_tersedia: int, pesan: str) -> None:
        super().__init__(pesan)
        self._poin_diminta = poin_diminta
        self._saldo_tersedia = saldo_tersedia

    def get_poin_diminta(self) -> int: return self._poin_diminta
    def get_saldo_tersedia(self) -> int: return self._saldo_tersedia


class PembayaranKurangException(KasirException):
    """Dilempar saat uang tunai pembayaran kurang dari total tagihan akhir faktur."""

    def __init__(self, tagihan_akhir: int, uang_dibayar: int, pesan: str) -> None:
        super().__init__(pesan)
        self._tagihan_akhir = tagihan_akhir
        self._uang_dibayar = uang_dibayar

    def get_tagihan_akhir(self) -> int: return self._tagihan_akhir
    def get_uang_dibayar(self) -> int: return self._uang_dibayar

    def get_kekurangan(self) -> int:
        return max(0, self._tagihan_akhir - self._uang_dibayar)


# endregion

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
    """Kontrak Strategy Pattern agar aturan promo dapat ditukar saat checkout."""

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
        # Gabungkan kuantitas per SKU agar scan terpisah atas produk yang sama tetap terhitung bundling.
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

    @abstractmethod
    def get_nilai_info_khusus_csv(self) -> str:
        ...

    def hitung_nominal_diskon(self) -> int:
        return max(0, self._harga - self.hitung_harga_jual())

    def hitung_harga_setelah_diskon(self) -> int:
        return self.hitung_harga_jual()

    def get_label_diskon(self) -> str:
        return self.get_label_status_jual()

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

    def get_nilai_info_khusus_csv(self) -> str:
        return self.__tanggal_kadaluarsa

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

    def get_nilai_info_khusus_csv(self) -> str:
        return self.__kondisi_kemasan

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
        """Menukar poin member dengan potongan Rupiah (1 poin = Rp 1)."""
        if jumlah_poin < self.MIN_REDEEM_POIN:
            raise PoinTidakCukupException(
                jumlah_poin,
                self.__poin,
                f"Penukaran minimal {Barang.format_rupiah(self.MIN_REDEEM_POIN)} poin "
                f"(diminta: {Barang.format_rupiah(jumlah_poin)} poin, "
                f"saldo Anda: {Barang.format_rupiah(self.__poin)} poin).",
            )
        if jumlah_poin > self.__poin:
            raise PoinTidakCukupException(
                jumlah_poin,
                self.__poin,
                f"Saldo poin tidak mencukupi (diminta: {Barang.format_rupiah(jumlah_poin)} poin, "
                f"saldo Anda: {Barang.format_rupiah(self.__poin)} poin).",
            )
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

# region ITEMBELANJA & TRANSAKSI (MULTIPLE INTERFACES + CUSTOM EXCEPTIONS)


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
    VERSI_PROGRAM = "Versi 3f20"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"
    WAKTU_TRANSAKSI_DEFAULT = "01/12/2026 11:00 WIB"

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
    def get_daftar_item(self) -> list[ItemBelanja]: return self.__daftar_item
    def get_strategi_promo(self) -> StrategiPromo: return self.__strategi_promo
    def get_potongan_promo(self) -> int: return self.__potongan_promo
    def get_poin_ditukar(self) -> int: return self.__poin_ditukar
    def get_potongan_poin(self) -> int: return self.__potongan_poin
    def get_uang_bayar(self) -> int: return self.__uang_bayar
    def get_poin_didapat(self) -> int: return self.__poin_didapat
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
        """Menambahkan produk sambil menegakkan aturan bisnis via Custom Exception."""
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
            raise BarangTidakLayakJualException(
                barang_atau_kode.get_kode(),
                barang_atau_kode.get_label_status_jual(),
                f"Produk [{barang_atau_kode.get_kode()} - {barang_atau_kode.get_nama()}] "
                f"berstatus {barang_atau_kode.get_label_status_jual()} dan dilarang dijual!",
            )
        total_qty = qty + self.hitung_qty_di_keranjang(barang_atau_kode)
        if not barang_atau_kode.is_stok_cukup(total_qty):
            raise StokTidakCukupException(
                barang_atau_kode.get_kode(),
                total_qty,
                barang_atau_kode.get_stok(),
                f"Stok [{barang_atau_kode.get_kode()} - {barang_atau_kode.get_nama()}] "
                f"tidak mencukupi (diminta: {total_qty}, stok tersedia: {barang_atau_kode.get_stok()}).",
            )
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
        if jumlah_poin == 0:
            return 0
        potongan = self.__pelanggan.redeem_poin(jumlah_poin)
        if potongan > 0:
            self.__poin_ditukar += jumlah_poin
            self.__potongan_poin += potongan
        return potongan

    def hitung_total_akhir(self) -> int:
        return max(0, self.hitung_total_setelah_promo() - self.__potongan_poin)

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

    def proses_pelunasan(self, uang_dibayar: int) -> None:
        """Memvalidasi kecukupan pembayaran sebelum memotong stok dan menambah poin."""
        if not self.__daftar_item:
            return
        total_akhir = self.hitung_total_akhir()
        if uang_dibayar < total_akhir:
            kekurangan = total_akhir - uang_dibayar
            raise PembayaranKurangException(
                total_akhir,
                uang_dibayar,
                f"Uang dibayar Rp {Barang.format_rupiah(uang_dibayar)} "
                f"kurang Rp {Barang.format_rupiah(kekurangan)} "
                f"dari tagihan Rp {Barang.format_rupiah(total_akhir)}!",
            )
        self.__uang_bayar = uang_dibayar
        for item in self.__daftar_item:
            if item.get_barang() is not None:
                item.get_barang().kurangi_stok(item.get_kuantitas())
        if self.__pelanggan is not None:
            self.__poin_didapat = self.__pelanggan.proses_poin_belanja(total_akhir)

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
        print(f"Waktu Transaksi       : {self.WAKTU_TRANSAKSI_DEFAULT}")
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
                berkas.write(f"Waktu Transaksi       : {self.WAKTU_TRANSAKSI_DEFAULT}\n")
                berkas.write(
                    f"Kasir / Engine        : PBO {self.VERSI_PROGRAM} "
                    "(Custom Exception Hierarchy: KasirException)\n"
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


# endregion

# region LAPISAN PERSISTENCE: REPOSITORY MASTER & DAO RIWAYAT (TRY-EXCEPT-FINALLY)


class BarangRepository(ABC):
    """Kontrak Repository untuk entitas katalog barang polimorfis."""

    @abstractmethod
    def muat_semua(self) -> list[Barang]:
        ...

    @abstractmethod
    def simpan_semua(self, daftar_barang: list[Barang]) -> None:
        ...


class PelangganRepository(ABC):
    """Kontrak Repository untuk entitas pelanggan polimorfis (Reguler & Member)."""

    @abstractmethod
    def muat_semua(self) -> list[Pelanggan]:
        ...

    @abstractmethod
    def simpan_semua(self, daftar_pelanggan: list[Pelanggan]) -> None:
        ...


class TransaksiDao(ABC):
    """Kontrak Data Access Object (DAO) khusus persistensi riwayat transaksi Header-Detail."""

    @abstractmethod
    def simpan_transaksi(self, trx: Transaksi) -> None:
        ...

    @abstractmethod
    def hitung_jumlah_transaksi_tersimpan(self) -> int:
        ...

    @abstractmethod
    def muat_ringkasan_riwayat(self) -> list[str]:
        ...


def _bersihkan_teks_csv(teks: str | None) -> str:
    return "" if teks is None else teks.replace(";", ",").strip()


def _parse_int_aman(nilai: str, nilai_bawaan: int = 0) -> int:
    try:
        return int(nilai.strip())
    except ValueError:
        return nilai_bawaan


def _buat_seed_barang_awal() -> list[Barang]:
    return [
        BarangKonsumsi("BRG06", "Kopi Bubuk Robusta Lampung 250 g", "Minuman", 18000, 30, "05-12-2026"),
        BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"),
        BarangKonsumsi("BRG03", "Gula Pasir Kristal Putih 1 kg", "Sembako", 16500, 40, "18-11-2027"),
        BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "01-11-2026"),
    ]


def _buat_seed_pelanggan_awal() -> list[Pelanggan]:
    return [
        PelangganReguler("PLG-01", "Ibu Sari"),
        PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
        PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02", 0),
    ]


def _rekonstruksi_barang(
    kode: str, nama: str, kategori: str, harga: int, stok: int, jenis_subclass: str, info_khusus: str
) -> Barang:
    jenis_lower = jenis_subclass.strip().lower()
    if jenis_lower in ("barangrumahtangga", "rumah_tangga"):
        return BarangRumahTangga(kode, nama, kategori, harga, stok, info_khusus)
    return BarangKonsumsi(kode, nama, kategori, harga, stok, info_khusus)


def _rekonstruksi_pelanggan(
    id_plg: str, nama: str, tipe: str, no_member: str, poin: int
) -> Pelanggan:
    if tipe.strip().lower() == "member":
        return PelangganMember(id_plg, nama, no_member, poin)
    return PelangganReguler(id_plg, nama)


def _format_baris_ringkasan(
    no_trx: str,
    waktu: str,
    id_plg: str,
    nama_plg: str,
    nama_promo: str,
    pot_promo: int,
    poin_tukar: int,
    total_akhir: int,
    poin_dapat: int,
) -> str:
    return (
        f"[{no_trx} | {waktu}] {nama_plg} ({id_plg})"
        f" | Akhir: Rp {Barang.format_rupiah(total_akhir)}"
        f" | Promo: {nama_promo} (-Rp {Barang.format_rupiah(pot_promo)})"
        f" | Redeem: {poin_tukar} pt | Poin: +{poin_dapat}"
    )


class CsvBarangRepository(BarangRepository):
    """Implementasi BarangRepository berbasis CSV UTF-8 tanpa BOM dengan try-except-finally."""

    PEMISAH_CSV = ";"
    HEADER_CSV = "kode;nama;kategori;harga;stok;jenis_subclass;info_khusus"

    def __init__(self, path_csv: str = "katalog_3f20.csv") -> None:
        bersih = path_csv.strip() if path_csv else ""
        self.__path_csv = bersih if bersih else "katalog_3f20.csv"

    def muat_semua(self) -> list[Barang]:
        berkas = Path(self.__path_csv)
        if not berkas.exists() or berkas.stat().st_size == 0:
            seed = _buat_seed_barang_awal()
            try:
                self.simpan_semua(seed)
                print(f"[RECOVERY] Berkas '{self.__path_csv}' belum ada; seed 4 produk baseline dibuat.")
            finally:
                print(f"[FINALLY] Sumber daya pembaca katalog '{self.__path_csv}' ditutup dengan aman.")
            return seed

        hasil: list[Barang] = []
        pembaca = None
        nomor_baris = 0
        try:
            pembaca = berkas.open("r", encoding="utf-8-sig")
            for baris in pembaca:
                nomor_baris += 1
                bersih = baris.strip()
                if not bersih or bersih.lower().startswith("kode;"):
                    continue
                kolom = bersih.split(self.PEMISAH_CSV)
                if len(kolom) < 7:
                    print(
                        f"[CSV-WARN] Baris #{nomor_baris} pada '{self.__path_csv}' "
                        f"dilewati (kolom kurang dari 7): {bersih}"
                    )
                    continue
                try:
                    harga = int(kolom[3].strip())
                    stok = int(kolom[4].strip())
                except ValueError:
                    print(
                        f"[CSV-WARN] Baris #{nomor_baris} pada '{self.__path_csv}' "
                        f"dilewati (angka harga/stok tidak valid): {bersih}"
                    )
                    continue
                hasil.append(
                    _rekonstruksi_barang(
                        kolom[0].strip(),
                        kolom[1].strip(),
                        kolom[2].strip(),
                        harga,
                        stok,
                        kolom[5].strip(),
                        kolom[6].strip(),
                    )
                )
        except OSError as exc:
            print(f"[RECOVERY] Gagal membaca '{self.__path_csv}' ({exc}); memuat seed awal.")
            return _buat_seed_barang_awal()
        finally:
            if pembaca is not None:
                try:
                    pembaca.close()
                    print(f"[FINALLY] Aliran pembaca katalog '{self.__path_csv}' ditutup aman.")
                except OSError:
                    print(f"[CSV-WARN] Gagal menutup aliran pembaca '{self.__path_csv}'.")

        if not hasil:
            seed = _buat_seed_barang_awal()
            self.simpan_semua(seed)
            print(f"[RECOVERY] Tidak ada baris valid di '{self.__path_csv}'; seed awal dipulihkan.")
            return seed
        return hasil

    def simpan_semua(self, daftar_barang: list[Barang]) -> None:
        if daftar_barang is None:
            return
        try:
            with open(self.__path_csv, "w", encoding="utf-8", newline="\n") as penulis:
                penulis.write(self.HEADER_CSV + "\n")
                for b in daftar_barang:
                    if b is None:
                        continue
                    penulis.write(
                        f"{_bersihkan_teks_csv(b.get_kode())}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(b.get_nama())}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(b.get_kategori())}{self.PEMISAH_CSV}"
                        f"{b.get_harga()}{self.PEMISAH_CSV}"
                        f"{b.get_stok()}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(b.get_jenis_subclass())}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(b.get_nilai_info_khusus_csv())}\n"
                    )
        except OSError:
            print(f"[PERINGATAN] Gagal menyimpan katalog ke '{self.__path_csv}'.")


class CsvPelangganRepository(PelangganRepository):
    """Implementasi PelangganRepository berbasis CSV UTF-8 tanpa BOM."""

    PEMISAH_CSV = ";"
    HEADER_CSV = "id;nama;tipe;no_member;poin"

    def __init__(self, path_csv: str = "pelanggan_3f20.csv") -> None:
        bersih = path_csv.strip() if path_csv else ""
        self.__path_csv = bersih if bersih else "pelanggan_3f20.csv"

    def muat_semua(self) -> list[Pelanggan]:
        berkas = Path(self.__path_csv)
        if not berkas.exists() or berkas.stat().st_size == 0:
            seed = _buat_seed_pelanggan_awal()
            self.simpan_semua(seed)
            print(f"[RECOVERY] Berkas '{self.__path_csv}' belum ada; seed 3 pelanggan dibuat.")
            return seed

        hasil: list[Pelanggan] = []
        pembaca = None
        nomor_baris = 0
        try:
            pembaca = berkas.open("r", encoding="utf-8-sig")
            for baris in pembaca:
                nomor_baris += 1
                bersih = baris.strip()
                if not bersih or bersih.lower().startswith("id;"):
                    continue
                kolom = bersih.split(self.PEMISAH_CSV)
                if len(kolom) < 5:
                    print(
                        f"[CSV-WARN] Baris #{nomor_baris} pada '{self.__path_csv}' "
                        "dilewati (kolom kurang dari 5)."
                    )
                    continue
                try:
                    poin = int(kolom[4].strip())
                except ValueError:
                    print(
                        f"[CSV-WARN] Baris #{nomor_baris} pada '{self.__path_csv}' "
                        "memiliki poin tidak valid; diset 0."
                    )
                    poin = 0
                hasil.append(
                    _rekonstruksi_pelanggan(
                        kolom[0].strip(),
                        kolom[1].strip(),
                        kolom[2].strip(),
                        kolom[3].strip(),
                        poin,
                    )
                )
        except OSError:
            print(f"[RECOVERY] Gagal membaca '{self.__path_csv}', memuat seed awal.")
            return _buat_seed_pelanggan_awal()
        finally:
            if pembaca is not None:
                try:
                    pembaca.close()
                except OSError:
                    print(f"[CSV-WARN] Gagal menutup aliran pembaca '{self.__path_csv}'.")

        if not hasil:
            seed = _buat_seed_pelanggan_awal()
            self.simpan_semua(seed)
            print("[RECOVERY] Tidak ada data pelanggan valid; seed awal dipulihkan.")
            return seed
        return hasil

    def simpan_semua(self, daftar_pelanggan: list[Pelanggan]) -> None:
        if daftar_pelanggan is None:
            return
        try:
            with open(self.__path_csv, "w", encoding="utf-8", newline="\n") as penulis:
                penulis.write(self.HEADER_CSV + "\n")
                for p in daftar_pelanggan:
                    if p is None:
                        continue
                    no_member = p.get_no_member() if isinstance(p, PelangganMember) else "-"
                    poin = p.get_poin() if isinstance(p, PelangganMember) else 0
                    penulis.write(
                        f"{_bersihkan_teks_csv(p.get_id_pelanggan())}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(p.get_nama_pelanggan())}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(p.get_jenis_pelanggan())}{self.PEMISAH_CSV}"
                        f"{_bersihkan_teks_csv(no_member)}{self.PEMISAH_CSV}"
                        f"{poin}\n"
                    )
        except OSError:
            print(f"[PERINGATAN] Gagal menyimpan data pelanggan ke '{self.__path_csv}'.")


class CsvTransaksiDao(TransaksiDao):
    """Implementasi DAO berbasis pasangan berkas CSV Header-Detail mode append UTF-8 tanpa BOM."""

    HEADER_RIWAYAT_CSV = (
        "no_transaksi;waktu;id_pelanggan;nama_pelanggan;total_tagihan;nama_promo;"
        "potongan_promo;poin_ditukar;potongan_poin;total_akhir;uang_bayar;kembalian;poin_didapat"
    )
    HEADER_DETAIL_CSV = "no_transaksi;kode_barang;nama_barang;qty;harga_jual;subtotal"

    def __init__(
        self,
        path_header_csv: str = "riwayat_transaksi_3f20.csv",
        path_detail_csv: str = "detail_item_3f20.csv",
    ) -> None:
        bersih_hdr = path_header_csv.strip() if path_header_csv else ""
        bersih_det = path_detail_csv.strip() if path_detail_csv else ""
        self.__path_header_csv = bersih_hdr if bersih_hdr else "riwayat_transaksi_3f20.csv"
        self.__path_detail_csv = bersih_det if bersih_det else "detail_item_3f20.csv"

    @staticmethod
    def __perlu_tulis_header(path_berkas: str) -> bool:
        berkas = Path(path_berkas)
        return not berkas.exists() or berkas.stat().st_size == 0

    def simpan_transaksi(self, trx: Transaksi) -> None:
        if trx is None:
            return
        header_baru = self.__perlu_tulis_header(self.__path_header_csv)
        detail_baru = self.__perlu_tulis_header(self.__path_detail_csv)

        try:
            with open(self.__path_header_csv, "a", encoding="utf-8", newline="\n") as penulis_hdr:
                if header_baru:
                    penulis_hdr.write(self.HEADER_RIWAYAT_CSV + "\n")
                p = trx.get_pelanggan()
                id_pelanggan = p.get_id_pelanggan() if p is not None else "-"
                nama_pelanggan = p.get_nama_pelanggan() if p is not None else "-"
                nama_promo = trx.get_strategi_promo().get_nama_promo() if trx.get_strategi_promo() else "Tanpa Promo"
                penulis_hdr.write(
                    f"{_bersihkan_teks_csv(trx.get_no_transaksi())};"
                    f"{_bersihkan_teks_csv(Transaksi.WAKTU_TRANSAKSI_DEFAULT)};"
                    f"{_bersihkan_teks_csv(id_pelanggan)};"
                    f"{_bersihkan_teks_csv(nama_pelanggan)};"
                    f"{trx.hitung_total_tagihan()};"
                    f"{_bersihkan_teks_csv(nama_promo)};"
                    f"{trx.get_potongan_promo()};"
                    f"{trx.get_poin_ditukar()};"
                    f"{trx.get_potongan_poin()};"
                    f"{trx.hitung_total_akhir()};"
                    f"{trx.get_uang_bayar()};"
                    f"{trx.hitung_kembalian()};"
                    f"{trx.get_poin_didapat()}\n"
                )
        except OSError:
            print(f"[PERINGATAN] Gagal menulis header transaksi ke '{self.__path_header_csv}'.")
            return

        jumlah_baris_detail = 0
        try:
            with open(self.__path_detail_csv, "a", encoding="utf-8", newline="\n") as penulis_det:
                if detail_baru:
                    penulis_det.write(self.HEADER_DETAIL_CSV + "\n")
                for item in trx.get_daftar_item():
                    if item is None or item.get_barang() is None:
                        continue
                    b = item.get_barang()
                    penulis_det.write(
                        f"{_bersihkan_teks_csv(trx.get_no_transaksi())};"
                        f"{_bersihkan_teks_csv(b.get_kode())};"
                        f"{_bersihkan_teks_csv(b.get_nama())};"
                        f"{item.get_kuantitas()};"
                        f"{b.hitung_harga_jual()};"
                        f"{item.hitung_subtotal()}\n"
                    )
                    jumlah_baris_detail += 1
        except OSError:
            print(f"[PERINGATAN] Gagal menulis detail item ke '{self.__path_detail_csv}'.")
            return

        print(
            f"[DAO] Transaksi {trx.get_no_transaksi()} ({jumlah_baris_detail} baris detail) "
            f"disimpan ke {self.__path_header_csv} & {self.__path_detail_csv}."
        )

    def hitung_jumlah_transaksi_tersimpan(self) -> int:
        berkas = Path(self.__path_header_csv)
        if not berkas.exists() or berkas.stat().st_size == 0:
            return 0
        jumlah = 0
        try:
            with berkas.open("r", encoding="utf-8-sig") as pembaca:
                for baris in pembaca:
                    bersih = baris.strip()
                    if not bersih or bersih.lower().startswith("no_transaksi;"):
                        continue
                    jumlah += 1
        except OSError:
            return 0
        return jumlah

    def muat_ringkasan_riwayat(self) -> list[str]:
        ringkasan: list[str] = []
        berkas = Path(self.__path_header_csv)
        if not berkas.exists() or berkas.stat().st_size == 0:
            return ringkasan
        try:
            with berkas.open("r", encoding="utf-8-sig") as pembaca:
                for baris in pembaca:
                    bersih = baris.strip()
                    if not bersih or bersih.lower().startswith("no_transaksi;"):
                        continue
                    kolom = bersih.split(";")
                    if len(kolom) < 13:
                        continue
                    ringkasan.append(
                        _format_baris_ringkasan(
                            kolom[0].strip(),
                            kolom[1].strip(),
                            kolom[2].strip(),
                            kolom[3].strip(),
                            kolom[5].strip(),
                            _parse_int_aman(kolom[6], 0),
                            _parse_int_aman(kolom[7], 0),
                            _parse_int_aman(kolom[9], 0),
                            _parse_int_aman(kolom[12], 0),
                        )
                    )
        except OSError:
            print(f"[PERINGATAN] Gagal memuat riwayat dari '{self.__path_header_csv}'.")
        return ringkasan


# endregion

# region KASIR CONTROLLER (MULTI-EXCEPT CUSTOM EXCEPTION + REPOSITORY + DAO)


class Kasir:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3f20"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    INPUT_VALID = 1
    INPUT_INVALID = 0
    INPUT_EOF = -1

    def __init__(
        self,
        prefix_transaksi: str,
        barang_repo: BarangRepository | None = None,
        pelanggan_repo: PelangganRepository | None = None,
        transaksi_dao: TransaksiDao | None = None,
    ) -> None:
        self.__prefix_transaksi = prefix_transaksi
        self.__barang_repo = barang_repo if barang_repo is not None else CsvBarangRepository()
        self.__pelanggan_repo = pelanggan_repo if pelanggan_repo is not None else CsvPelangganRepository()
        self.__transaksi_dao = transaksi_dao if transaksi_dao is not None else CsvTransaksiDao()
        self.__etalase: list[Barang] = []
        self.__daftar_pelanggan: list[Pelanggan] = []
        self.__daftar_promo: list[StrategiPromo] = []
        self.__riwayat_transaksi: list[Transaksi] = []
        self.__total_pelanggan_terlayani = 0
        self.__total_omset_shift = 0
        self.__antrian_token: list[str] = []
        self.__inisialisasi()

    def __inisialisasi(self) -> None:
        self.__etalase = list(self.__barang_repo.muat_semua())
        self.__daftar_pelanggan = list(self.__pelanggan_repo.muat_semua())
        self.__inisialisasi_promo()

    def __inisialisasi_promo(self) -> None:
        self.__daftar_promo = [
            PromoNormal(),
            PromoJumatBerkah(),
            PromoHariRaya(),
            PromoBundling(),
        ]

    def cetak_dokumen_cetakable(self, objek_cetak: Cetakable | None) -> None:
        if objek_cetak is not None:
            objek_cetak.cetak_ke_konsol()

    def hitung_total_potensi_diskon_etalase(self) -> int:
        total_potensi = 0
        for item_diskon in self.__etalase:
            if isinstance(item_diskon, Diskonable):
                total_potensi += item_diskon.hitung_nominal_diskon()
        return total_potensi

    def __buat_nomor_transaksi(self, urutan: int) -> str:
        return f"{self.__prefix_transaksi}{urutan:03d}"

    def __baca_bilangan_bulat(self) -> tuple[int, int]:
        """Membaca bilangan bulat dengan try-except ValueError (fondasi 3f10)."""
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
        """Menangkap Custom Exception spesifik dari `Transaksi.tambah_item`."""
        try:
            if trx.tambah_item(target, qty):
                print(
                    f"[OK] {prefix_ok}{qty} unit [{target.get_nama()}] "
                    f"@ Rp {Barang.format_rupiah(target.hitung_harga_jual())} "
                    "berhasil dimasukkan ke keranjang belanja."
                )
                return True
            return False
        except BarangTidakLayakJualException as exc:
            print(f"[GALAT-BarangTidakLayakJualException] {exc}")
            return False
        except StokTidakCukupException as exc:
            print(f"[GALAT-StokTidakCukupException] {exc}")
            return False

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
        print("Masukkan Kode SKU Barang (misal BRG06): ", end="")
        kode_sku = self.__baca_token_teks()
        if kode_sku is None:
            return False
        target = Transaksi.cari_barang_by_kode(kode_sku, self.__etalase)
        if target is None:
            print(f"[GALAT] Kode barang '{kode_sku}' tidak ditemukan di etalase!")
            return True
        if not target.is_layak_jual():
            self.__tambah_ke_transaksi_dengan_guard(trx, target, 1, f"(Scan SKU {target.get_kode()}) ")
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
            if jml_poin > trx.hitung_total_setelah_promo():
                print(
                    f"[GALAT] Poin ditukar tidak boleh melebihi sisa tagihan Rp "
                    f"{Barang.format_rupiah(trx.hitung_total_setelah_promo())}!"
                )
                continue
            try:
                potongan = trx.terapkan_redeem_poin(jml_poin)
                print(
                    f"[OK] Berhasil menukar {Barang.format_rupiah(jml_poin)} poin "
                    f"(-Rp {Barang.format_rupiah(potongan)}). "
                    f"Total tagihan akhir: Rp {Barang.format_rupiah(trx.hitung_total_akhir())}"
                )
                return True
            except PoinTidakCukupException as exc:
                print(f"[GALAT-PoinTidakCukupException] {exc}")

    def tampilkan_header_program(self) -> None:
        jml_tersimpan = self.__transaksi_dao.hitung_jumlah_transaksi_tersimpan()
        print("=" * 82)
        print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3f20)")
        print("       PBO ENGINE: CUSTOM EXCEPTION HIERARCHY (KASIREXCEPTION & SUBCLASS)")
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
        print(
            f"[DAO INIT] Jumlah transaksi tersimpan di disk: {jml_tersimpan} "
            f"| Nomor nota berikutnya: {self.__buat_nomor_transaksi(jml_tersimpan + 1)}"
        )

    def tampilkan_footer_program(self) -> None:
        print("=" * 82)
        print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        print("         Program Kasir 3f20 Selesai Dieksekusi dengan Bersih & Tertib.")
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
        kode_nota = self.__buat_nomor_transaksi(no_urut_transaksi)
        print(f"\n>>> MEMULAI TRANSAKSI KONSUMEN #{no_urut_transaksi} [{kode_nota}] <<<")
        pelanggan = self.__pilih_pelanggan()
        if pelanggan is None:
            return 0
        print(f"[INFO] Melayani: {pelanggan.format_teks_cetak()}")

        trx = Transaksi(kode_nota, pelanggan)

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
                self.__tambah_ke_transaksi_dengan_guard(trx, target, 1, "")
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
            try:
                trx.proses_pelunasan(bayar)
                break
            except PembayaranKurangException as exc:
                print(f"[GALAT-PembayaranKurangException] {exc}")

        self.__riwayat_transaksi.append(trx)
        self.cetak_dokumen_cetakable(trx)
        trx.ekspor_nota_berkas(f"struk_{trx.get_no_transaksi()}.txt")

        # Persistensi terpadu: update stok katalog, update poin pelanggan, dan append header-detail DAO.
        self.__barang_repo.simpan_semua(self.__etalase)
        self.__pelanggan_repo.simpan_semua(self.__daftar_pelanggan)
        self.__transaksi_dao.simpan_transaksi(trx)

        return trx.hitung_total_akhir()

    def tampilkan_rekapitulasi_shift(self) -> None:
        print()
        print("=" * 82)
        print("   LAPORAN REKAPITULASI SHIFT KASIR, REPOSITORY & DAO RIWAYAT TRANSAKSI")
        print("=" * 82)
        print(f"Total Pelanggan Terlayani : {self.__total_pelanggan_terlayani} Orang")
        print(f"Total Omset Penjualan     : Rp {Barang.format_rupiah(self.__total_omset_shift)}")

        print("\nRINGKASAN TRANSAKSI SHIFT AKTIF:")
        total_diskon_shift = 0
        for t in self.__riwayat_transaksi:
            print(f" - {t.format_teks_cetak()}")
            total_diskon_shift += t.hitung_nominal_diskon()
        print(f"Total Diskon Transaksi Shift   : Rp {Barang.format_rupiah(total_diskon_shift)}")
        print(
            "Potensi Diskon Unit Etalase    : Rp "
            f"{Barang.format_rupiah(self.hitung_total_potensi_diskon_etalase())}"
        )

        histori_tersimpan = self.__transaksi_dao.muat_ringkasan_riwayat()
        print(f"\nHISTORI TRANSAKSI TERSIMPAN PERMANEN VIA DAO ({len(histori_tersimpan)} Faktur):")
        for baris_riwayat in histori_tersimpan:
            print(f" * {baris_riwayat}")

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
            no_urut_berikutnya = self.__transaksi_dao.hitung_jumlah_transaksi_tersimpan() + 1
            self.__total_pelanggan_terlayani += 1
            self.__total_omset_shift += self.proses_satu_pelanggan(no_urut_berikutnya)
            if not self.__konfirmasi_lanjut_sesi():
                break
        self.tampilkan_rekapitulasi_shift()
        self.tampilkan_footer_program()


if __name__ == "__main__":
    barang_repo: BarangRepository = CsvBarangRepository("katalog_3f20.csv")
    pelanggan_repo: PelangganRepository = CsvPelangganRepository("pelanggan_3f20.csv")
    transaksi_dao: TransaksiDao = CsvTransaksiDao("riwayat_transaksi_3f20.csv", "detail_item_3f20.csv")
    kasir = Kasir("TRX261201-", barang_repo, pelanggan_repo, transaksi_dao)
    kasir.jalankan_shift()


# endregion

# region LAMPIRAN FOOTER CATATAN TEKNIS
"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3f20 PYTHON
============================================================================
1. Hierarki Custom Exception Domain (`KasirException` & 4 Subclass):
   - Mewarisi `Exception` agar dapat ditangkap secara spesifik (`except
     StokTidakCukupException as exc:`) maupun secara umum (`except KasirException:`).
   - Setiap subclass membawa konteks numerik bisnis seperti `get_diminta()`,
     `get_stok_tersedia()`, `get_status_kelayakan()`, dan `get_kekurangan()`.

2. Pemisahan Tanggung Jawab (Raise di Model, Except di Controller):
   - Model (`Transaksi`, `PelangganMember`) fokus melempar exception ketika
     aturan bisnis dilanggar tanpa mencetak pesan ke layar.
   - Controller (`Kasir`) menangkap tiap subclass dan mencetak format seragam
     `[GALAT-<NamaException>] <pesan>`.

3. Kolaborasi Custom Exception & Standard Try-Except-Finally (I/O):
   - `CsvBarangRepository.muat_semua()` memakai `try / except OSError / finally`
     eksplisit untuk memulihkan berkas hilang (`[RECOVERY]`), melewati baris CSV
     korup (`[CSV-WARN]`), serta menjamin aliran ditutup (`[FINALLY]`).

4. Potensi Kesalahan Pemula (Common Pitfalls):
   - Menulis `except KasirException:` SEBELUM subclass spesifiknya sehingga
     cabang subclass tidak pernah dieksekusi.
   - Menggunakan bare `except:` tanpa tipe exception, sehingga bug tersembunyi
     atau `KeyboardInterrupt` ikut tertelan diam-diam.
============================================================================
"""
# endregion
