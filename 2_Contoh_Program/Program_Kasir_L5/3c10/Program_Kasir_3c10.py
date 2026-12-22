"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3c10 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3c10.py
Versi Program : Versi 3c10 (Polimorfisme Statis: Method & Constructor Overloading)

Deskripsi & Evolusi dari Versi 3b20 ke Versi 3c10:
Pada Versi 3c10 ini, kita masuk ke pilar Polimorfisme Statis melalui mekanisme
Overloading serta padanan idiomatiknya di Python:
1. Padanan Constructor Overloading (Default Parameter):
   - `BarangRumahTangga.__init__`: parameter opsional `kondisi_kemasan="BAIK"`
     memungkinkan pemanggilan dengan 5 argumen atau 6 argumen.
   - `PelangganMember.__init__`: parameter opsional `poin_awal=0`
     memungkinkan registrasi member baru dengan 3 argumen atau member lama 4 argumen.
2. Padanan Method Overloading pada `Transaksi.tambah_item(...)`:
   - `tambah_item(barang, kuantitas)`        : tambah objek Barang + qty eksplisit.
   - `tambah_item(barang)`                   : mode cepat 1 unit (default qty = 1).
   - `tambah_item(kode_sku, qty, etalase)`   : scan kode SKU (type dispatch `str`).
3. Katalog Master Dosen (4 Produk Acak Baru Non-Sekuensial):
   - BRG02 : Minyak Goreng Sawit 2 L               (BarangKonsumsi, 10-09-2027)
   - BRG17 : Pasta Gigi Perlindungan Enamel 120 g  (BarangRumahTangga, 5 arg -> BAIK)
   - BRG08 : Susu Kental Manis Putih 370 g         (BarangKonsumsi, 22-11-2026)
   - BRG14 : Saus Sambal Ekstra Pedas Botol 335 ml (BarangKonsumsi, 05-06-2027)

Catatan Komparasi C++ & Java (Aturan 13):
- Di C++17 & Java, overloading bersifat statis (compile-time): dua method atau
  konstruktor dengan nama sama tetapi daftar parameter berbeda dibedakan oleh
  compiler. Di Python yang bersifat dynamically typed, mendefinisikan dua method
  bernama sama dalam satu class akan membuat definisi kedua MENIMPA yang pertama!
- Oleh karena itu, padanan idiomatik overloading di Python menggunakan:
  (a) Default parameter (`kondisi_kemasan="BAIK"`, `poin_awal=0`), dan
  (b) Parameter opsional + type dispatch (`isinstance(..., str)`).

Standar Penamaan Internasional (PEP 8):
- Class           : PascalCase (`BarangRumahTangga`, `PelangganMember`, `Transaksi`)
- Method/Variabel : snake_case (`tambah_item`, `cari_barang_by_kode`, `poin_awal`)
- Konstanta       : UPPER_SNAKE_CASE (`RUPIAH_PER_POIN`, `MIN_REDEEM_POIN`)
- Atribut         : `_atribut` (protected konvensi) vs `__atribut` (private mangling)
============================================================================
"""

from datetime import date, datetime
import sys


# ============================================================================
# HIERARKI 1: BARANG -> BARANGKONSUMSI & BARANGRUMAHTANGGA
# ============================================================================


class Barang:
    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int) -> None:
        # Single underscore (_atribut) adalah konvensi 'protected' resmi Python (PEP 8)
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

    def get_jenis_subclass(self) -> str:
        return "Barang"

    def tampilkan_baris(self, no_urut: int) -> None:
        print(
            f"| {no_urut:2d} | {self._kode:<6s} | {self._nama:<44s} | "
            f"{self._kategori:<18s} | {self.get_jenis_subclass():<17s} | "
            f"Rp {self.format_rupiah(self._harga):>9s} | {self._stok:4d} |"
        )

    def tampilkan_detail(self) -> None:
        print(f"Kode            : {self._kode}")
        print(f"Nama            : {self._nama}")
        print(f"Kategori        : {self._kategori}")
        print(f"Harga           : Rp {self.format_rupiah(self._harga)} (Stok: {self._stok})")


class BarangKonsumsi(Barang):
    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int, tanggal_kadaluarsa: str) -> None:
        super().__init__(kode, nama, kategori, harga, stok)
        self.__tanggal_kadaluarsa = tanggal_kadaluarsa

    def get_tanggal_kadaluarsa(self) -> str:
        return self.__tanggal_kadaluarsa

    def is_mendekati_kadaluarsa(self, sisa_hari_ambang: int) -> bool:
        try:
            tgl_exp = datetime.strptime(self.__tanggal_kadaluarsa, "%d-%m-%Y").date()
            sisa_hari = (tgl_exp - date.today()).days
            return sisa_hari <= sisa_hari_ambang
        except ValueError:
            return False

    def get_jenis_subclass(self) -> str:
        return "BarangKonsumsi"

    def tampilkan_detail(self) -> None:
        print(f"[Konsumsi] {self._kode} - {self._nama}")
        print(
            f"Kategori        : {self._kategori} | Harga: Rp {self.format_rupiah(self._harga)} "
            f"| Stok: {self._stok}"
        )
        print(f"Tgl. Kadaluarsa : {self.__tanggal_kadaluarsa}")
        if self.is_mendekati_kadaluarsa(30):
            print("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!")


class BarangRumahTangga(Barang):
    @staticmethod
    def __is_kondisi_valid(kondisi: str) -> bool:
        return kondisi in ("BAIK", "RUSAK_RINGAN", "RUSAK_BERAT")

    # Padanan Constructor Overloading di Python:
    # C++17 & Java membutuhkan 2 konstruktor + constructor delegation/chaining;
    # Python cukup memberi nilai bawaan `kondisi_kemasan="BAIK"` pada satu __init__.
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

    def get_jenis_subclass(self) -> str:
        return "BarangRumahTangga"

    def tampilkan_detail(self) -> None:
        print(f"[Rumah Tangga] {self._kode} - {self._nama}")
        print(
            f"Kategori        : {self._kategori} | Harga: Rp {self.format_rupiah(self._harga)} "
            f"| Stok: {self._stok}"
        )
        print(f"Kondisi Kemasan : {self.__kondisi_kemasan}")


# ============================================================================
# HIERARKI 2: PELANGGAN -> PELANGGANREGULER & PELANGGANMEMBER
# ============================================================================


class Pelanggan:
    def __init__(self, id_pelanggan: str, nama_pelanggan: str) -> None:
        self._id_pelanggan = id_pelanggan
        self._nama_pelanggan = nama_pelanggan

    def get_id_pelanggan(self) -> str: return self._id_pelanggan
    def get_nama_pelanggan(self) -> str: return self._nama_pelanggan
    def get_jenis_pelanggan(self) -> str: return "Pelanggan"
    def hitung_poin_baru(self, total_belanja: int) -> int: return 0
    def proses_poin_belanja(self, total_belanja: int) -> int: return 0

    def get_ringkasan_status(self) -> str:
        return f"{self._nama_pelanggan} [{self.get_jenis_pelanggan()}]"

    def tampilkan_info(self) -> None:
        print(f"{self._id_pelanggan} | {self._nama_pelanggan} | Tipe: {self.get_jenis_pelanggan()}")


class PelangganReguler(Pelanggan):
    def get_jenis_pelanggan(self) -> str: return "Reguler"
    def hitung_poin_baru(self, total_belanja: int) -> int: return 0

    def tampilkan_info(self) -> None:
        print(
            f"| {self._id_pelanggan:<8s} | {self._nama_pelanggan:<16s} | "
            f"{'Reguler':<10s} | {'-':<14s} | {'0 poin':>10s} |"
        )


class PelangganMember(Pelanggan):
    RUPIAH_PER_POIN = 100
    MIN_REDEEM_POIN = 1000

    # Padanan Constructor Overloading:
    # Dipanggil 3 argumen untuk member baru (otomatis poin_awal=0) atau 4 argumen untuk member lama.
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
    def get_jenis_pelanggan(self) -> str: return "Member"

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


# ============================================================================
# ITEMBELANJA & TRANSAKSI (PADANAN OVERLOADING TAMBAH_ITEM)
# ============================================================================


class ItemBelanja:
    def __init__(self, barang: Barang, kuantitas: int) -> None:
        self.__barang = barang
        self.__kuantitas = max(1, kuantitas)

    def get_barang(self) -> Barang: return self.__barang
    def get_kuantitas(self) -> int: return self.__kuantitas

    def hitung_subtotal(self) -> int:
        return 0 if self.__barang is None else self.__barang.get_harga() * self.__kuantitas

    def tampilkan_baris_item(self, no_urut: int) -> None:
        if self.__barang is None:
            return
        print(
            f"{no_urut}. {self.__barang.get_nama():<42s} x {self.__kuantitas:3d} "
            f"@ Rp {Barang.format_rupiah(self.__barang.get_harga()):>7s} "
            f"= Rp {Barang.format_rupiah(self.hitung_subtotal()):>9s}"
        )


class Transaksi:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3c10"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    def __init__(self, no_transaksi: str, pelanggan: Pelanggan) -> None:
        self.__no_transaksi = no_transaksi
        self.__pelanggan = pelanggan
        self.__daftar_item: list[ItemBelanja] = []
        self.__uang_bayar = 0
        self.__poin_didapat = 0

    # Helper pencarian SKU (case-insensitive) — dipakai ulang agar tidak ada duplikasi loop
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
            f"Total Tagihan         : Rp {Barang.format_rupiah(self.hitung_total_tagihan())}",
            f"Uang Dibayar          : Rp {Barang.format_rupiah(self.__uang_bayar)}",
            f"Uang Kembalian        : Rp {Barang.format_rupiah(self.hitung_kembalian())}",
            f"Poin Transaksi Ini    : +{Barang.format_rupiah(self.__poin_didapat)} poin",
        ]
        if self.__pelanggan is not None:
            baris.append(f"Status Pelanggan      : {self.__pelanggan.get_ringkasan_status()}")
        return baris

    def get_no_transaksi(self) -> str: return self.__no_transaksi
    def get_uang_bayar(self) -> int: return self.__uang_bayar
    def set_uang_bayar(self, nominal: int) -> None: self.__uang_bayar = nominal if nominal >= 0 else 0
    def is_keranjang_kosong(self) -> bool: return len(self.__daftar_item) == 0

    def hitung_qty_di_keranjang(self, barang: Barang) -> int:
        return sum(item.get_kuantitas() for item in self.__daftar_item if item.get_barang() is barang)

    # Padanan Method Overloading (3 bentuk pemanggilan dalam 1 method Python):
    # - tambah_item(barang, qty)          -> setara Overload #1 Java/C++
    # - tambah_item(barang)               -> setara Overload #2 Java/C++ (default qty = 1)
    # - tambah_item(kode, qty, etalase)   -> setara Overload #3 Java/C++ (type dispatch str)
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
        total_qty = qty + self.hitung_qty_di_keranjang(barang_atau_kode)
        if not barang_atau_kode.is_stok_cukup(total_qty):
            return False
        self.__daftar_item.append(ItemBelanja(barang_atau_kode, qty))
        return True

    def hitung_total_tagihan(self) -> int:
        return sum(item.hitung_subtotal() for item in self.__daftar_item)

    def is_pembayaran_cukup(self) -> bool:
        return len(self.__daftar_item) > 0 and self.__uang_bayar >= self.hitung_total_tagihan()

    def hitung_kembalian(self) -> int:
        total = self.hitung_total_tagihan()
        return (self.__uang_bayar - total) if self.__uang_bayar >= total else 0

    def proses_pelunasan(self) -> None:
        if not self.is_pembayaran_cukup():
            return
        for item in self.__daftar_item:
            if item.get_barang() is not None:
                item.get_barang().kurangi_stok(item.get_kuantitas())
        if self.__pelanggan is not None:
            self.__poin_didapat = self.__pelanggan.proses_poin_belanja(self.hitung_total_tagihan())

    def cetak_ringkasan_keranjang(self) -> None:
        print("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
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
                berkas.write(f"Kasir / Engine        : PBO {self.VERSI_PROGRAM} (Polimorfisme Statis: Overloading)\n")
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
                        f"Rp {Barang.format_rupiah(b.get_harga()):>9s} | "
                        f"Rp {Barang.format_rupiah(item.hitung_subtotal()):>10s}\n"
                    )
                berkas.write("----------------------------------------------------------------------------------\n")
                for baris in self.__buat_ringkasan_pembayaran():
                    berkas.write(baris + "\n")
                berkas.write("==================================================================================\n")
                berkas.write("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
                berkas.write("                      Terima Kasih Atas Kunjungan Anda!\n")
            print(f"[INFO] Nota resmi berhasil diekspor ke '{nama_berkas}'")
        except OSError:
            print(f"[PERINGATAN] Gagal menulis nota ke berkas '{nama_berkas}'.")


# ============================================================================
# KASIR CONTROLLER (ETALASE, PELANGGAN & MODE INPUT OVERLOADING)
# ============================================================================


class Kasir:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3c10"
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
        self.__total_pelanggan_terlayani = 0
        self.__total_omset_shift = 0
        self.__antrian_token: list[str] = []
        self.__inisialisasi_katalog()
        self.__inisialisasi_pelanggan()

    # 4 barang acak baru non-sekuensial (BRG17 memakai default argumen -> kondisi_kemasan = "BAIK")
    def __inisialisasi_katalog(self) -> None:
        self.__etalase = [
            BarangKonsumsi("BRG02", "Minyak Goreng Sawit 2 L", "Sembako", 34000, 30, "10-09-2027"),
            BarangRumahTangga("BRG17", "Pasta Gigi Perlindungan Enamel 120 g", "Perlengkapan Mandi", 13500, 40),
            BarangKonsumsi("BRG08", "Susu Kental Manis Putih 370 g", "Minuman", 12500, 45, "22-11-2026"),
            BarangKonsumsi("BRG14", "Saus Sambal Ekstra Pedas Botol 335 ml", "Bumbu Dapur", 15000, 35, "05-06-2027"),
        ]

    def __inisialisasi_pelanggan(self) -> None:
        self.__daftar_pelanggan = [
            PelangganReguler("PLG-01", "Ibu Sari"),
            PelangganMember("PLG-02", "Pak Andi", "MBR-2026-01", 1200),
            # Panggil 3 argumen untuk member baru (default poin_awal = 0)
            PelangganMember("PLG-03", "Mba Rina", "MBR-2026-02"),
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
        print("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", end="")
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

    # Menangani mode [9]: Padanan Overload tambah_item(barang) -> otomatis 1 unit
    def __tangani_mode_cepat_satu_unit(self, trx: Transaksi) -> bool:
        print(f"Pilih Nomor Barang Cepat 1 Unit (1-{len(self.__etalase)}): ", end="")
        status, pilihan = self.__baca_bilangan_bulat()
        if status == self.INPUT_EOF:
            return False
        if status == self.INPUT_INVALID or pilihan < 1 or pilihan > len(self.__etalase):
            print(f"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {len(self.__etalase)}.")
            return True
        target = self.__etalase[pilihan - 1]
        # Panggil padanan OVERLOAD #2 (1 argumen -> kuantitas default = 1)
        if not trx.tambah_item(target):
            print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
            return True
        print(f"[OK] (Overload 1 Unit) 1 unit [{target.get_nama()}] berhasil dimasukkan ke keranjang belanja.")
        return True

    # Menangani mode [8]: Padanan Overload tambah_item(kode_sku, qty, etalase)
    def __tangani_mode_scan_sku(self, trx: Transaksi) -> bool:
        print("Masukkan Kode SKU Barang (misal BRG02): ", end="")
        kode_sku = self.__baca_token_teks()
        if kode_sku is None:
            return False
        target = Transaksi.cari_barang_by_kode(kode_sku, self.__etalase)
        if target is None:
            print(f"[GALAT] Kode barang '{kode_sku}' tidak ditemukan di etalase!")
            return True
        print("Masukkan Kuantitas Beli: ", end="")
        status_qty, qty = self.__baca_bilangan_bulat()
        if status_qty == self.INPUT_EOF:
            return False
        if status_qty == self.INPUT_INVALID or qty <= 0:
            print("[GALAT] Kuantitas harus bilangan bulat positif!")
            return True
        # Panggil padanan OVERLOAD #3 (berbasis String SKU)
        if not trx.tambah_item(kode_sku, qty, self.__etalase):
            print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
            return True
        print(f"[OK] (Overload Scan SKU {target.get_kode()}) {qty} unit [{target.get_nama()}] berhasil dimasukkan ke keranjang belanja.")
        return True

    def tampilkan_header_program(self) -> None:
        print("=" * 82)
        print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3c10)")
        print("        PBO ENGINE: POLIMORFISME STATIS (METHOD & CONSTRUCTOR OVERLOADING)")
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
        print("         Program Kasir 3c10 Selesai Dieksekusi dengan Bersih & Tertib.")
        print(f"Pengembang : {self.NAMA_PENGEMBANG}")
        print(f"Mahasiswa  : {self.nama_mahasiswa} | NPM: {self.npm_mahasiswa} | Kelas: {self.kelas_mahasiswa}")
        print(f"Versi Program : {self.VERSI_PROGRAM}")
        print("=" * 82)

    def tampilkan_detail_katalog(self) -> None:
        print("\nINSPEKSI DETAIL SUBCLASS (TERMASUK HASIL CONSTRUCTOR OVERLOAD):")
        print("-" * 82)
        for b in self.__etalase:
            b.tampilkan_detail()
            print("-" * 82)

    def tampilkan_daftar_pelanggan(self) -> None:
        print("\nDAFTAR PELANGGAN TERDAFTAR (CONSTRUCTOR OVERLOAD MEMBER BARU):")
        print("-" * 69)
        print("| No | ID       | Nama Pelanggan   | Tipe       | No. Member     | Saldo Poin |")
        print("-" * 69)
        for i, p in enumerate(self.__daftar_pelanggan, start=1):
            print(f"| {i:2d} ", end="")
            p.tampilkan_info()
        print("-" * 69)

    def tampilkan_tabel_etalase(self) -> None:
        print("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):")
        print("-" * 118)
        print("| No | Kode   | Nama Produk                                  | Kategori           | Subclass          | Harga Satuan | Stok |")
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
            print(f"Masukkan Kuantitas Beli untuk [{target.get_nama()}]: ", end="")
            status_qty, qty = self.__baca_bilangan_bulat()
            if status_qty == self.INPUT_EOF:
                return 0
            if status_qty == self.INPUT_INVALID or qty <= 0:
                print("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            # Panggil padanan OVERLOAD #1 (Objek Barang + kuantitas eksplisit)
            if not trx.tambah_item(target, qty):
                print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
                continue
            print(f"[OK] {qty} unit [{target.get_nama()}] berhasil dimasukkan ke keranjang belanja.")

        trx.cetak_ringkasan_keranjang()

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
            kekurangan = trx.hitung_total_tagihan() - trx.get_uang_bayar()
            print(f"[PERINGATAN] Uang kurang sebesar Rp {Barang.format_rupiah(kekurangan)}! Silakan bayar pas atau lebih.")

        trx.proses_pelunasan()
        trx.cetak_struk()
        trx.ekspor_nota_berkas(f"struk_{trx.get_no_transaksi()}.txt")
        return trx.hitung_total_tagihan()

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


# ============================================================================
# MULAI LOGIKA PROGRAM UTAMA
# ============================================================================
if __name__ == "__main__":
    kasir = Kasir("TRX261201-")
    kasir.jalankan_shift()


"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX) - VERSI 3c10 PYTHON
============================================================================
1. Rangkuman Alur Eksekusi & Padanan Overloading:
   - Konstruktor default parameter pada `BarangRumahTangga(kondisi_kemasan="BAIK")`
     dan `PelangganMember(poin_awal=0)` meniru Constructor Overloading Java/C++
     secara idiomatik tanpa menduplikasi body konstruktor.
   - `Transaksi.tambah_item` memakai parameter opsional + type dispatch
     `isinstance(barang_atau_kode, str)` untuk melayani 3 gaya pemanggilan:
     (a) `tambah_item(barang, qty)`, (b) `tambah_item(barang)` (qty=1), dan
     (c) `tambah_item(kode_sku, qty, etalase)` yang mendelegasikan ke (a).

2. Catatan Teknis & Pembeda Bahasa (Python vs C++17 / Java):
   - Di C++ & Java, fungsi/method dengan nama sama dan parameter berbeda dipilih
     pada tahap kompilasi (Static/Compile-Time Polymorphism).
   - Di Python, hanya ada satu slot nama di namespace class (`__dict__`). Karena
     itu Python tidak memiliki native method overloading, melainkan memanfaatkan
     default arguments, `*args`, `isinstance`, atau `@functools.singledispatchmethod`.
   - `cari_barang_by_kode` dipisahkan sebagai `@staticmethod` agar `Transaksi`
     dan `Kasir` berbagi satu logika pencarian SKU case-insensitive (prinsip DRY).

3. Potensi Kesalahan Pemula (Common Pitfalls):
   - Menulis `qty = kuantitas or 1`: ini BUG fatal saat pemanggil mengirim `0`
     (falsy di Python) sehingga `0` berubah menjadi `1` alih-alih ditolak! Gunakan
     pemeriksaan eksplisit `qty = 1 if kuantitas is None else kuantitas`.
   - Menulis dua `def tambah_item(...)` berturut-turut di Python: definisi
     pertama akan tertimpa oleh definisi kedua tanpa pesan error dari interpreter.
============================================================================
"""
