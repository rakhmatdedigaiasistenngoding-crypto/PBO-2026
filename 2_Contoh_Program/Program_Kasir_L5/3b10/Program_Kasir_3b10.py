"""
============================================================================
PROGRAM KASIR TOKO RETAIL WARUNG MAKMUR JAYA - VERSI 3b10 (PYTHON)
============================================================================
Nama Program  : Program_Kasir_3b10.py
Versi Program : Versi 3b10 (Pewarisan / Inheritance: BarangKonsumsi & BarangRumahTangga)

Deskripsi & Evolusi dari Versi 3a30 ke Versi 3b10:
- Superclass 'Barang' menyimpan 5 atribut privat (__kode, __nama, __kategori,
  __harga, __stok) menggunakan name mangling '__' dan method tampilkan_detail().
- Subclass 'BarangKonsumsi(Barang)' menambah __tanggal_kadaluarsa & super().__init__().
- Subclass 'BarangRumahTangga(Barang)' menambah __kondisi_kemasan & super().__init__().
- ItemBelanja & Transaksi tidak berubah (dynamic typing + inheritance bekerja mulus).

Catatan Edukasi Standar Penamaan Internasional (PEP 8):
- Class             : PascalCase -> BarangKonsumsi, BarangRumahTangga
- Method & Variabel : snake_case -> tanggal_kadaluarsa, is_mendekati_kadaluarsa
- Konstanta         : UPPER_SNAKE_CASE -> NAMA_PENGEMBANG, VERSI_PROGRAM
============================================================================
"""

from datetime import date, datetime


class Barang:
    @staticmethod
    def format_rupiah(nominal: int) -> str:
        if nominal == 0:
            return "0"
        negatif = nominal < 0
        teks = str(abs(nominal))
        hasil = []
        for idx, ch in enumerate(reversed(teks)):
            if idx > 0 and idx % 3 == 0:
                hasil.append(".")
            hasil.append(ch)
        res = "".join(reversed(hasil))
        return f"-{res}" if negatif else res

    def __init__(self, kode: str, nama: str, kategori: str, harga: int, stok: int) -> None:
        self.__kode = kode
        self.__nama = nama
        self.__kategori = kategori
        self.__harga = max(0, harga)
        self.__stok = max(0, stok)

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

    def set_stok(self, stok_baru: int) -> None:
        if stok_baru >= 0:
            self.__stok = stok_baru

    def is_stok_cukup(self, kuantitas: int) -> bool:
        return 0 < kuantitas <= self.__stok

    def kurangi_stok(self, kuantitas: int) -> None:
        if self.is_stok_cukup(kuantitas):
            self.__stok -= kuantitas

    def get_jenis_subclass(self) -> str:
        return "Barang"

    def tampilkan_baris(self, no_urut: int) -> None:
        print(
            f"| {no_urut:2d} | {self.__kode:<6} | {self.__nama:<40} | "
            f"{self.__kategori:<18} | {self.get_jenis_subclass():<17} | "
            f"Rp {self.format_rupiah(self.__harga):>9} | {self.__stok:4d} |"
        )

    def tampilkan_detail(self) -> None:
        print(f"Kode            : {self.__kode}")
        print(f"Nama            : {self.__nama}")
        print(f"Kategori        : {self.__kategori}")
        print(f"Harga           : Rp {self.format_rupiah(self.__harga)} (Stok: {self.__stok})")


class BarangKonsumsi(Barang):
    def __init__(
        self, kode: str, nama: str, kategori: str, harga: int, stok: int, tanggal_kadaluarsa: str
    ) -> None:
        super().__init__(kode, nama, kategori, harga, stok)
        self.__tanggal_kadaluarsa = tanggal_kadaluarsa

    def get_tanggal_kadaluarsa(self) -> str:
        return self.__tanggal_kadaluarsa

    def is_mendekati_kadaluarsa(self, sisa_hari_ambang: int) -> bool:
        try:
            tgl_exp = datetime.strptime(self.__tanggal_kadaluarsa, "%d-%m-%Y").date()
            return (tgl_exp - date.today()).days <= sisa_hari_ambang
        except ValueError:
            return False

    def get_jenis_subclass(self) -> str:
        return "BarangKonsumsi"

    def tampilkan_detail(self) -> None:
        super().tampilkan_detail()
        print(f"Tgl. Kadaluarsa : {self.__tanggal_kadaluarsa}")
        if self.is_mendekati_kadaluarsa(30):
            print("[PERINGATAN] Produk ini mendekati atau melewati tanggal kedaluwarsa!")


class BarangRumahTangga(Barang):
    __KONDISI_VALID = {"BAIK", "RUSAK_RINGAN", "RUSAK_BERAT"}

    def __init__(
        self, kode: str, nama: str, kategori: str, harga: int, stok: int, kondisi_kemasan: str
    ) -> None:
        super().__init__(kode, nama, kategori, harga, stok)
        self.__kondisi_kemasan = (
            kondisi_kemasan if kondisi_kemasan in self.__KONDISI_VALID else "BAIK"
        )

    def get_kondisi_kemasan(self) -> str:
        return self.__kondisi_kemasan

    def set_kondisi_kemasan(self, kondisi: str) -> None:
        if kondisi in self.__KONDISI_VALID:
            self.__kondisi_kemasan = kondisi

    def get_jenis_subclass(self) -> str:
        return "BarangRumahTangga"

    def tampilkan_detail(self) -> None:
        super().tampilkan_detail()
        print(f"Kondisi Kemasan : {self.__kondisi_kemasan}")


class ItemBelanja:
    def __init__(self, barang: Barang, kuantitas: int) -> None:
        self.__barang = barang
        self.__kuantitas = max(0, kuantitas)

    def get_barang(self) -> Barang:
        return self.__barang

    def get_kuantitas(self) -> int:
        return self.__kuantitas

    def hitung_subtotal(self) -> int:
        return self.__barang.get_harga() * self.__kuantitas if self.__barang else 0

    def tampilkan_baris_item(self, no_urut: int) -> None:
        if not self.__barang:
            return
        print(
            f"{no_urut}. {self.__barang.get_nama():<40} x {self.__kuantitas:3d} "
            f"@ Rp {Barang.format_rupiah(self.__barang.get_harga()):>7} = "
            f"Rp {Barang.format_rupiah(self.hitung_subtotal()):>9}"
        )


class Transaksi:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3b10"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    def __init__(self, no_transaksi: str) -> None:
        self.__no_transaksi = no_transaksi
        self.__daftar_item: list[ItemBelanja] = []
        self.__uang_bayar = 0

    def __buat_ringkasan_pembayaran(self) -> list[str]:
        return [
            f"Total Tagihan         : Rp {Barang.format_rupiah(self.hitung_total_tagihan())}",
            f"Uang Dibayar          : Rp {Barang.format_rupiah(self.__uang_bayar)}",
            f"Uang Kembalian        : Rp {Barang.format_rupiah(self.hitung_kembalian())}",
        ]

    def get_no_transaksi(self) -> str:
        return self.__no_transaksi

    def get_uang_bayar(self) -> int:
        return self.__uang_bayar

    def set_uang_bayar(self, nominal: int) -> None:
        self.__uang_bayar = nominal if nominal >= 0 else 0

    def is_keranjang_kosong(self) -> bool:
        return len(self.__daftar_item) == 0

    def tambah_item(self, barang: Barang, kuantitas: int) -> bool:
        if not barang or kuantitas <= 0:
            return False
        total_qty = kuantitas + sum(
            item.get_kuantitas() for item in self.__daftar_item if item.get_barang() is barang
        )
        if not barang.is_stok_cukup(total_qty):
            return False
        self.__daftar_item.append(ItemBelanja(barang, kuantitas))
        return True

    def hitung_total_tagihan(self) -> int:
        return sum(item.hitung_subtotal() for item in self.__daftar_item)

    def is_pembayaran_cukup(self) -> bool:
        return (not self.is_keranjang_kosong()) and self.__uang_bayar >= self.hitung_total_tagihan()

    def hitung_kembalian(self) -> int:
        total = self.hitung_total_tagihan()
        return (self.__uang_bayar - total) if self.__uang_bayar >= total else 0

    def proses_pelunasan(self) -> None:
        if not self.is_pembayaran_cukup():
            return
        for item in self.__daftar_item:
            item.get_barang().kurangi_stok(item.get_kuantitas())

    def cetak_ringkasan_keranjang(self) -> None:
        print("\nRINGKASAN KERANJANG BELANJA (OBJEK TRANSAKSI):")
        print("-" * 78)
        for i, item in enumerate(self.__daftar_item, start=1):
            item.tampilkan_baris_item(i)
        print("-" * 78)
        print(f"TOTAL TAGIHAN BELANJA : Rp {Barang.format_rupiah(self.hitung_total_tagihan())}")

    def cetak_struk(self) -> None:
        print("\n" + "=" * 78)
        print("                    STRUK PEMBELIAN WARUNG MAKMUR JAYA")
        print("=" * 78)
        print(f"No. Transaksi         : {self.__no_transaksi}")
        print("Waktu Transaksi       : 30/11/2026 14:00 WIB")
        print("-" * 78)
        for i, item in enumerate(self.__daftar_item, start=1):
            item.tampilkan_baris_item(i)
        print("-" * 78)
        for baris in self.__buat_ringkasan_pembayaran():
            print(baris)
        print("=" * 78)

    def ekspor_nota_berkas(self, nama_berkas: str) -> None:
        try:
            with open(nama_berkas, "w", encoding="utf-8", newline="\n") as berkas:
                berkas.write("=" * 78 + "\n")
                berkas.write("                WARUNG MAKMUR JAYA - NOTA RESMI KONSUMEN\n")
                berkas.write("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung\n")
                berkas.write("=" * 78 + "\n")
                berkas.write(f"No. Transaksi         : {self.__no_transaksi}\n")
                berkas.write("Waktu Transaksi       : 30/11/2026 14:00 WIB\n")
                berkas.write(f"Kasir / Engine        : PBO {self.VERSI_PROGRAM} (Pewarisan: BarangKonsumsi & BarangRumahTangga)\n")
                berkas.write(f"Identitas             : {self.NAMA_PENGEMBANG} | {self.nama_mahasiswa} ({self.npm_mahasiswa} / {self.kelas_mahasiswa})\n")
                berkas.write("-" * 78 + "\n")
                berkas.write(f"{'Nama Barang':<40}| {'Qty':>3} | {'Harga':<12} | {'Subtotal':<13}\n")
                berkas.write("-" * 78 + "\n")
                for item in self.__daftar_item:
                    b = item.get_barang()
                    berkas.write(
                        f"{b.get_nama():<40}| {item.get_kuantitas():3d} | "
                        f"Rp {Barang.format_rupiah(b.get_harga()):>9} | "
                        f"Rp {Barang.format_rupiah(item.hitung_subtotal()):>10}\n"
                    )
                berkas.write("-" * 78 + "\n")
                for baris in self.__buat_ringkasan_pembayaran():
                    berkas.write(baris + "\n")
                berkas.write("=" * 78 + "\n")
                berkas.write("     Barang yang dibeli dapat ditukar 1x24 jam dengan nota ini.\n")
                berkas.write("                      Terima Kasih Atas Kunjungan Anda!\n")
            print(f"[INFO] Nota resmi berhasil diekspor ke '{nama_berkas}'")
        except OSError:
            print(f"[PERINGATAN] Gagal menulis nota ke berkas '{nama_berkas}'.")


class Kasir:
    NAMA_PENGEMBANG = "Rakhmat Dedi G"
    VERSI_PROGRAM = "Versi 3b10"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"

    def __init__(self, prefix_transaksi: str) -> None:
        self.__prefix_transaksi = prefix_transaksi
        self.__etalase: list[Barang] = []
        self.__total_pelanggan = 0
        self.__total_omset = 0
        self.__inisialisasi_katalog()

    def __inisialisasi_katalog(self) -> None:
        self.__etalase = [
            BarangRumahTangga("BRG19", "Cairan Pencuci Piring Jeruk Nipis 750 ml", "Perlengkapan Rumah", 14000, 45, "BAIK"),
            BarangKonsumsi("BRG07", "Teh Celup Melati Kotak 25s", "Minuman", 7500, 50, "15-06-2027"),
            BarangRumahTangga("BRG15", "Sabun Mandi Batang 85 g", "Perlengkapan Mandi", 4500, 70, "RUSAK_RINGAN"),
            BarangKonsumsi("BRG12", "Mie Instan Goreng Spesial 85 g", "Makanan Cepat Saji", 3500, 100, "05-12-2026"),
        ]

    def __baca_bilangan_bulat(self, prompt: str) -> int | None:
        while True:
            try:
                teks = input(prompt).strip()
            except EOFError:
                return None
            try:
                return int(teks)
            except ValueError:
                print("[GALAT] Input harus berupa bilangan bulat!")

    def tampilkan_header_program(self) -> None:
        print("=" * 80)
        print("             WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL (VERSI 3b10)")
        print("        PBO ENGINE: PEWARISAN (BARANG -> KONSUMSI & RUMAH TANGGA)")
        print("       Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
        print("=" * 80)
        print(f"Identitas Pengembang : {self.NAMA_PENGEMBANG}")
        print("-" * 80)
        print("Identitas Mahasiswa  :")
        print(f"Nama          : {self.nama_mahasiswa}")
        print(f"NPM           : {self.npm_mahasiswa}")
        print(f"Kelas         : {self.kelas_mahasiswa}")
        print(f"Versi Program : {self.VERSI_PROGRAM}")
        print("-" * 80)

    def tampilkan_footer_program(self) -> None:
        print("=" * 80)
        print("         TERIMA KASIH TELAH MENGGUNAKAN SISTEM KASIR PBO WARUNG MAKMUR JAYA")
        print("         Program Kasir 3b10 Selesai Dieksekusi dengan Bersih & Tertib.")
        print(f"Pengembang : {self.NAMA_PENGEMBANG}")
        print(f"Mahasiswa  : {self.nama_mahasiswa} | NPM: {self.npm_mahasiswa} | Kelas: {self.kelas_mahasiswa}")
        print(f"Versi Program : {self.VERSI_PROGRAM}")
        print("=" * 80)

    def tampilkan_detail_katalog(self) -> None:
        print("\nINSPEKSI DETAIL KHUSUS SUBCLASS (@Override tampilkan_detail):")
        print("-" * 80)
        for b in self.__etalase:
            b.tampilkan_detail()
            print("-" * 80)

    def tampilkan_tabel_etalase(self) -> None:
        print("\nDAFTAR ETALASE PRODUK TOKO (UPCASTING SUBCLASS -> BARANG):")
        print("-" * 114)
        print("| No | Kode   | Nama Produk                              | Kategori           | Subclass          | Harga Satuan | Stok |")
        print("-" * 114)
        for i, b in enumerate(self.__etalase, start=1):
            b.tampilkan_baris(i)
        print("-" * 114)

    def proses_satu_pelanggan(self, no_urut: int) -> int:
        print(f"\n>>> MEMULAI TRANSAKSI KONSUMEN #{no_urut} <<<")
        trx = Transaksi(f"{self.__prefix_transaksi}{no_urut:03d}")

        while True:
            self.tampilkan_tabel_etalase()
            pilihan = self.__baca_bilangan_bulat(f"Pilih Nomor Barang (1-{len(self.__etalase)}) atau 0 untuk Selesai: ")
            if pilihan is None:
                return 0
            if pilihan == 0:
                if trx.is_keranjang_kosong():
                    print("[PERINGATAN] Keranjang masih kosong! Silakan pilih minimal 1 produk.")
                    continue
                break
            if not (1 <= pilihan <= len(self.__etalase)):
                print(f"[GALAT] Nomor produk tidak valid! Masukkan angka antara 1 dan {len(self.__etalase)}.")
                continue

            target = self.__etalase[pilihan - 1]
            qty = self.__baca_bilangan_bulat(f"Masukkan Kuantitas Beli untuk [{target.get_nama()}]: ")
            if qty is None:
                return 0
            if qty <= 0:
                print("[GALAT] Kuantitas harus bilangan bulat positif!")
                continue
            if not trx.tambah_item(target, qty):
                print(f"[GALAT] Stok tidak mencukupi! Sisa stok [{target.get_nama()}] adalah {target.get_stok()}.")
                continue
            print(f"[OK] {qty} unit [{target.get_nama()}] berhasil dimasukkan ke keranjang belanja.")

        trx.cetak_ringkasan_keranjang()
        while True:
            bayar = self.__baca_bilangan_bulat("\nMasukkan Uang Tunai Pembayaran (Rp): ")
            if bayar is None:
                return 0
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
        print("\n" + "=" * 80)
        print("           LAPORAN REKAPITULASI SHIFT KASIR & AUDIT STOK OBJEK")
        print("=" * 80)
        print(f"Total Pelanggan Terlayani : {self.__total_pelanggan} Orang")
        print(f"Total Omset Penjualan     : Rp {Barang.format_rupiah(self.__total_omset)}")
        print("\nSTATUS SISA STOK PADA OBJEK ETALASE:")
        print("-" * 91)
        print("| No | Kode   | Nama Produk                              | Kategori           | Sisa Stok |")
        print("-" * 91)
        for i, b in enumerate(self.__etalase, start=1):
            print(f"| {i:2d} | {b.get_kode():<6} | {b.get_nama():<40} | {b.get_kategori():<18} | {b.get_stok():9d} |")
        print("-" * 91)

    def jalankan_shift(self) -> None:
        self.tampilkan_header_program()
        self.tampilkan_detail_katalog()
        while True:
            self.__total_pelanggan += 1
            self.__total_omset += self.proses_satu_pelanggan(self.__total_pelanggan)
            lanjut = self.__baca_bilangan_bulat("\nApakah ingin melayani pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ")
            if lanjut != 1:
                break
        self.tampilkan_rekapitulasi_shift()
        self.tampilkan_footer_program()


if __name__ == "__main__":
    kasir = Kasir("TRX261130-")
    kasir.jalankan_shift()

"""
============================================================================
LAMPIRAN FOOTER CATATAN TEKNIS (DEEP-DIVE APPENDIX)
============================================================================
- Pewarisan di Python ditulis 'class Subclass(Superclass):'.
- 'super().__init__(...)' memanggil konstruktor superclass Barang.
- Name mangling '__atribut' menyembunyikan atribut internal Barang sehingga
  subclass mengaksesnya lewat getter (get_harga(), get_nama(), dll.).
============================================================================
"""
