"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : Versi 2a30 (Orkestrasi Kasir Modular Terpadu & Clean Main Architecture)
Bahasa       : Python 3.12 (Prosedural Modular - Komparasi C++ Baseline)
Target UI    : CustomTkinter / PyQt / Flet (Desktop & Otomatisasi Cepat)
============================================================================

DESKRIPSI VERSI 2a30 (EVOLUSI DARI VERSI 2a21):
Pada Versi 2a21, validasi sudah dipisah ke fungsi predikat boolean. Namun
fungsi main() masih "gemuk" (bloated main) karena menampung detail loop
keranjang, pembayaran, pencetakan struk, dan rekapitulasi shift.
Pada Versi 2a30, kita menerapkan prinsip industri CLEAN MAIN ARCHITECTURE
dan Separation of Concerns (SoC):
1. Fungsi Orkestrasi Sesi Mandiri:
   - layaniTransaksiPelanggan(...) -> int
     Membungkus seluruh siklus belanja 1 pelanggan (tampil etalase, input
     keranjang dengan predikat guarding, pembayaran tunai, cetak struk) lalu
     mengembalikan (return) nominal total tagihan bersih ke main().
2. Prosedur Rekapitulasi Terisolasi:
   - cetakLaporanRekapitulasi(...) -> None
     Memisahkan laporan penutupan shift kasir dari fungsi main().
3. Clean Main Routine (<= 35 Baris):
   - Fungsi main() bertindak murni sebagai konduktor tingkat tinggi.
4. Paradigma Prosedural Modular:
   - Seluruh solusi masih memakai fungsi bebas dan list di RAM (BELUM
     memakai OOP/objek atau operasi berkas permanen).

NAMING CONVENTIONS & KOMPARASI C++ (PEP 8 - ATURAN 4.3 & ATURAN 13):
- Standar Resmi Python (PEP 8):
  * Fungsi & variabel reguler lazim memakai snake_case (misal: hitung_subtotal).
  * Konstanta modul memakai UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER, MAX_KERANJANG).
  * Nama kelas (nanti di Versi 3a) memakai PascalCase.
- Catatan Kompromi Kontrak Lintas Bahasa (Aturan 12 & 16):
  * Lima identitas wajib Aturan 12 (namaPengembang, namaMahasiswa,
    npmMahasiswa, kelasMahasiswa, versiProgram) serta nama fungsi inti
    (isPilihanValid, isKuantitasValid, isUangKurang, hitungSubtotal,
    hitungKembalian, layaniTransaksiPelanggan) memakai camelCase agar selaras
    dengan baseline C++ dan kontrak antarmuka lintas 9 bahasa.
- Perbandingan Sintaks dengan C++:
  * C++ memakai cout << ... << endl; sedangkan Python memakai print(...).
  * C++ bertipe statis (int, string, bool[]) sehingga wajib deklarasi tipe di
    awal; Python bertipe dinamis (duck typing) dengan type hints opsional (-> int).
  * C++ tidak punya pembungkus class wajib pada versi prosedural, sama seperti
    Python yang dapat langsung menulis fungsi def di tingkat modul.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
- Program contoh dosen ini memuat tepat 4 produk acak non-sekuensial:
  1. BRG09 - Kopi Bubuk Robusta Lampung 250 g (Rp 22500)
  2. BRG12 - Mie Instan Goreng Spesial 85 g   (Rp 3500)
  3. BRG01 - Beras Ramos Pandan Wangi 5 kg    (Rp 72500)
  4. BRG16 - Pasta Gigi Herbal                (Rp 12500)
- Atribut persediaan gudang dan ukuran kemasan sengaja dihilangkan agar
  dilengkapi mahasiswa pada tugas modifikasi (10 produk acak).
"""

import sys  # Pustaka sistem standar untuk akses stdin/stdout dan sys.exit(1) saat error fatal

# ============================================================================
# IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING HEADER & FOOTER)
# ============================================================================
# Pakai camelCase sesuai kontrak Aturan 12 (kompromi dari UPPER_SNAKE_CASE PEP 8)
namaPengembang = "Rakhmat Dedi G"
namaMahasiswa  = "Budi Santoso"
npmMahasiswa   = "22081010099"
kelasMahasiswa = "IF-26-PBO"
versiProgram   = "Versi 2a30"


# ============================================================================
# SUBPROGRAM PROSEDUR DEKORASI & PELAPORAN (return None / padanan 'void' C++)
# ============================================================================

def cetakGarisPemisah(karakter: str = "=", panjang: int = 74) -> None:
    """Mencetak garis horizontal dengan karakter dan panjang fleksibel."""
    # Operator '*' pada string mengulang karakter secara ringkas tanpa loop/setfill seperti C++
    print(karakter * panjang)


def tampilkanHeaderProgram() -> None:
    """Menampilkan banner pembuka aplikasi beserta seluruh identitas template Aturan 12."""
    cetakGarisPemisah("=", 74)
    print(f"             SISTEM KASIR WARUNG MAKMUR JAYA ({versiProgram})")  # f-string: padanan modern cout << ... di C++
    print("     Modul Orkestrasi Kasir Modular Terpadu & Clean Main Architecture")
    cetakGarisPemisah("=", 74)
    print(f"Pengembang : {namaPengembang}")
    print(f"Mahasiswa  : {namaMahasiswa} (NPM: {npmMahasiswa})")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"Status     : Baseline Reference {versiProgram} (Prosedural Modular)")
    cetakGarisPemisah("-", 74)
    print()


def tampilkanFooterProgram() -> None:
    """Menampilkan banner penutup shift kasir dan menegaskan kembali identitas Aturan 12."""
    print()
    cetakGarisPemisah("=", 74)
    print("                    STATUS SESI KASIR TELAH DITUTUP")
    cetakGarisPemisah("=", 74)
    print(f"Pengembang : {namaPengembang}")
    print(f"Mahasiswa  : {namaMahasiswa}")
    print(f"NPM        : {npmMahasiswa}")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"Versi      : {versiProgram} - Sesi Shift Kasir Berakhir dengan Aman")
    cetakGarisPemisah("=", 74)


def tampilkanEtalase(
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    jumlahMaster: int,
) -> None:
    """Menampilkan katalog 4 produk baseline dosen dalam tabel 5 kolom rapi."""
    print("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    cetakGarisPemisah("-", 83)
    # Format :<N (rata kiri) dan :>N (rata kanan) di f-string menggantikan setw/left/right di C++ tanpa bocor state
    print(f"{'No':<4}{'Kode':<8}{'Nama Barang':<35}{'Kategori':<21}{'Harga Satuan':>15}")
    cetakGarisPemisah("-", 83)

    for i in range(jumlahMaster):
        hargaTeks = f"Rp {harga[i]}"
        print(f"{i + 1:<4}{kode[i]:<8}{nama[i]:<35}{kategori[i]:<21}{hargaTeks:>15}")

    cetakGarisPemisah("-", 83)
    print()


def cetakStrukBelanja(
    nama: list[str],
    harga: list[int],
    keranjangIndex: list[int],
    keranjangQty: list[int],
    keranjangSubtotal: list[int],
    jumlahItem: int,
    totalTagihan: int,
    uangBayar: int,
    uangKembalian: int,
    waktuTransaksi: str,
) -> None:
    """Mencetak nota belanja fisik pelanggan setelah pembayaran dinyatakan lunas."""
    print()
    cetakGarisPemisah("-", 74)
    print("                            WARUNG MAKMUR JAYA")
    print("      Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("                   (Seputaran Kampus Teknokrat Indonesia)")
    cetakGarisPemisah("-", 74)
    print(f"Waktu Transaksi : {waktuTransaksi}")
    print(f"Kasir Bertugas  : {namaMahasiswa} ({npmMahasiswa})")
    cetakGarisPemisah("-", 74)
    print(f"{'No.':<4}{'Nama Barang':<35}{'Harga Satuan':>14}{'Qty':>6}{'Subtotal':>15}")
    cetakGarisPemisah("-", 74)

    for i in range(jumlahItem):
        idx = keranjangIndex[i]
        nomorStr = f"{i + 1}."
        hargaStr = f"Rp {harga[idx]}"
        subStr = f"Rp {keranjangSubtotal[i]}"
        print(f"{nomorStr:<4}{nama[idx]:<35}{hargaStr:>14}{keranjangQty[i]:>6}{subStr:>15}")

    cetakGarisPemisah("-", 74)
    print(f"{'Total Belanja Kotor':<48}: Rp {totalTagihan}")
    print(f"{'TOTAL TAGIHAN BERSIH':<48}: Rp {totalTagihan}")
    cetakGarisPemisah("-", 74)
    print(f"{'Uang Tunai Diterima':<48}: Rp {uangBayar}")
    print(f"{'Uang Kembalian':<48}: Rp {uangKembalian}")
    cetakGarisPemisah("=", 74)
    print("              TERIMA KASIH TELAH BERBELANJA DI WARUNG MAKMUR JAYA")
    print("      Layanan Konsumen & WhatsApp: 0811-7200-2026 (Area Kampus Teknokrat)")
    cetakGarisPemisah("-", 74)
    print("INFORMASI & KEBIJAKAN TOKO:")
    print("1. Barang yang dibeli dapat ditukar dalam 1x24 jam (wajib bawa struk asli).")
    print("2. Layanan pesan antar gratis radius 2 km dari Warung Makmur Jaya.")
    cetakGarisPemisah("=", 74)
    print()


def cetakLaporanRekapitulasi(totalPelanggan: int, totalOmset: int, waktuTutup: str) -> None:
    """Prosedur terisolasi untuk mencetak laporan penutupan shift kasir di akhir hari."""
    cetakGarisPemisah("=", 74)
    print("               LAPORAN REKAPITULASI PENUTUPAN SHIFT KASIR")
    cetakGarisPemisah("=", 74)
    print(f"Waktu Penutupan Shift       : {waktuTutup}")
    print(f"Kasir Bertugas              : {namaMahasiswa} (NPM: {npmMahasiswa})")
    print(f"Jumlah Pelanggan Dilayani   : {totalPelanggan} Orang")
    print(f"Total Omset Penjualan Bersih: Rp {totalOmset}")
    cetakGarisPemisah("=", 74)


# ============================================================================
# SUBPROGRAM FUNGSI KALKULASI & UTILITAS (return value)
# ============================================================================

def hitungSubtotal(harga: int, kuantitas: int) -> int:
    """Menghitung subtotal per item belanja (harga satuan x kuantitas)."""
    return harga * kuantitas


def hitungKembalian(totalTagihan: int, uangBayar: int) -> int:
    """Menghitung uang kembalian pelanggan (uang bayar - total tagihan)."""
    return uangBayar - totalTagihan


def dapatkanWaktuSistem() -> str:
    """Menyediakan jejak waktu transaksi standar Indonesia (dd-mm-yyyy HH:mm:ss)."""
    return "16-11-2026 10:30:00"


# ============================================================================
# SUBPROGRAM FUNGSI VALIDASI PREDIKAT (bool)
# ============================================================================

def isPilihanValid(pilihan: int, jumlahMaster: int) -> bool:
    """Memastikan nomor menu yang dipilih berada pada rentang [1, jumlahMaster]."""
    return 1 <= pilihan <= jumlahMaster  # Perbandingan berantai khas Python; padanan (p >= 1 && p <= n) di C++


def isKuantitasValid(kuantitas: int) -> bool:
    """Memastikan kuantitas barang bernilai positif (> 0)."""
    return kuantitas > 0


def isUangKurang(totalTagihan: int, uangBayar: int) -> bool:
    """Mengembalikan True jika uang pembayaran konsumen masih di bawah tagihan."""
    return uangBayar < totalTagihan


def isKonfirmasiValid(konfirmasi: int) -> bool:
    """Memastikan pilihan konfirmasi hanya bernilai biner numpad 1 (Ya) atau 0 (Tidak)."""
    return konfirmasi in (1, 0)


# ============================================================================
# HELPER INPUT DEFENSIF (ANTI-NON-NUMERIK & ANTI-HANG EOF)
# ============================================================================

def bacaBilanganBulat(prompt: str, pesanErrorNonAngka: str) -> int | None:
    """Membaca integer dari stdin dengan aman; mengembalikan None jika stream EOF."""
    while True:
        # Cetak prompt tanpa newline dan flush agar tampil seketika di terminal/pipe (padanan cout << prompt)
        print(prompt, end="", flush=True)
        baris = sys.stdin.readline()  # Mengembalikan "" hanya saat EOF; beda dengan cin >> yang melempar state failbit
        if baris == "":
            return None
        teks = baris.strip()
        if teks == "":
            continue
        try:
            return int(teks)
        except ValueError:  # Menangkap input huruf/simbol agar tidak crash; padanan cin.clear() + cin.ignore() di C++
            print(pesanErrorNonAngka)


def bacaKonfirmasi(prompt: str, pesanError: str) -> int:
    """Membaca pilihan 1/0 dengan validasi isKonfirmasiValid serta aman terhadap huruf atau EOF."""
    while True:
        nilai = bacaBilanganBulat(prompt, pesanError)
        if nilai is None:
            print()
            return 0
        if isKonfirmasiValid(nilai):
            print()
            return nilai
        print(pesanError)


# ============================================================================
# FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN (INTI VERSI 2a30)
# ============================================================================

def layaniTransaksiPelanggan(
    nomorPelanggan: int,
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    jumlahMaster: int,
) -> int:
    """Mengelola seluruh alur belanja 1 pelanggan secara terisolasi dan mengembalikan tagihan bersih."""
    # Keranjang list lokal: otomatis segar/kosong tiap panggilan agar state pelanggan sebelumnya tidak bocor
    MAX_KERANJANG = 50
    keranjangIndex: list[int] = []
    keranjangQty: list[int] = []
    keranjangSubtotal: list[int] = []

    waktuTransaksi = dapatkanWaktuSistem()
    print(f">>> MEMULAI TRANSAKSI PELANGGAN KE-{nomorPelanggan} <<<")
    print(f"Waktu Sistem : {waktuTransaksi}")
    cetakGarisPemisah("-", 74)

    tampilkanEtalase(kode, nama, kategori, harga, jumlahMaster)

    tambahBarangLagi = 1
    while tambahBarangLagi == 1:
        pesanErrorPilihan = f">> [PERINGATAN]: Pilihan tidak valid! Masukkan angka 1 sampai {jumlahMaster}."
        while True:
            pilihanNomor = bacaBilanganBulat(f"Pilih Nomor Barang (1 - {jumlahMaster}) : ", pesanErrorPilihan)
            if pilihanNomor is None:
                return 0
            if isPilihanValid(pilihanNomor, jumlahMaster):
                break
            print(pesanErrorPilihan)

        pesanErrorQty = ">> [PERINGATAN]: Kuantitas harus bernilai positif (minimal 1 unit)!"
        while True:
            kuantitasBeli = bacaBilanganBulat("Masukkan Jumlah Kuantitas Beli : ", pesanErrorQty)
            if kuantitasBeli is None:
                return 0
            if isKuantitasValid(kuantitasBeli):
                break
            print(pesanErrorQty)

        idx = pilihanNomor - 1
        subtotalItem = hitungSubtotal(harga[idx], kuantitasBeli)
        if len(keranjangIndex) < MAX_KERANJANG:
            keranjangIndex.append(idx)
            keranjangQty.append(kuantitasBeli)
            keranjangSubtotal.append(subtotalItem)

        print(f">> Item berhasil ditambahkan: {kuantitasBeli} x Rp {harga[idx]} = Rp {subtotalItem}\n")

        tambahBarangLagi = bacaKonfirmasi(
            "Tambah Barang Belanja Lain? (1: Ya / 0: Selesai): ",
            ">> [PERINGATAN]: Ketik 1 untuk tambah barang, atau 0 jika selesai.",
        )

    totalBelanjaKotor = sum(keranjangSubtotal)
    totalTagihanBersih = totalBelanjaKotor

    print(f"Total Belanja Kotor                             : Rp {totalBelanjaKotor}")
    print(f"TOTAL TAGIHAN BERSIH                            : Rp {totalTagihanBersih}")
    cetakGarisPemisah("-", 74)

    while True:
        uangPembayaran = bacaBilanganBulat(
            "Masukkan Uang Tunai Pembayaran (Rp) : ",
            ">> [PERINGATAN]: Masukkan angka nominal pembayaran yang valid!",
        )
        if uangPembayaran is None:
            return 0
        if not isUangKurang(totalTagihanBersih, uangPembayaran):
            break
        selisihKurang = totalTagihanBersih - uangPembayaran
        print(f">> [PERINGATAN]: Uang pembayaran kurang Rp {selisihKurang}! Silakan bayar ulang.")

    uangKembalian = hitungKembalian(totalTagihanBersih, uangPembayaran)
    cetakStrukBelanja(
        nama, harga, keranjangIndex, keranjangQty, keranjangSubtotal,
        len(keranjangIndex), totalTagihanBersih, uangPembayaran, uangKembalian, waktuTransaksi,
    )
    return totalTagihanBersih


# ============================================================================
# FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE: <= 35 BARIS KODE NON-KOMENTAR)
# ============================================================================

def main() -> None:
    # 1. Inisialisasi Master 4 Produk Acak Baseline & Akumulator Shift
    JUMLAH_MASTER = 4
    kodeBarang     = ["BRG09", "BRG12", "BRG01", "BRG16"]
    namaBarang     = ["Kopi Bubuk Robusta Lampung 250 g", "Mie Instan Goreng Spesial 85 g", "Beras Ramos Pandan Wangi 5 kg", "Pasta Gigi Herbal"]
    kategoriBarang = ["Minuman", "Makanan Cepat Saji", "Sembako", "Perlengkapan Rumah"]
    hargaBarang    = [22500, 3500, 72500, 12500]
    totalPelanggan, totalOmset = 0, 0

    # 2. Orkestrasi Alur Utama Kasir Multi-Pelanggan (pengganti do-while C++)
    tampilkanHeaderProgram()
    while True:
        totalPelanggan += 1
        totalOmset += layaniTransaksiPelanggan(totalPelanggan, kodeBarang, namaBarang, kategoriBarang, hargaBarang, JUMLAH_MASTER)
        lanjutKasir = bacaKonfirmasi("[KASIR POS]: Apakah ada transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", ">> [PERINGATAN]: Ketik 1 untuk sesi baru, atau 0 untuk tutup kasir.")
        if lanjutKasir != 1:
            break

    # 3. Penutupan Shift & Rekapitulasi Harian Terisolasi
    cetakLaporanRekapitulasi(totalPelanggan, totalOmset, dapatkanWaktuSistem())
    tampilkanFooterProgram()


if __name__ == "__main__":
    # Pastikan output memakai EOL '\n' konsisten lintas OS bila didukung oleh stream
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", newline="\n")
    try:
        main()
    except Exception as errorFatal:
        print(f">> [ERROR FATAL]: {errorFatal}", file=sys.stderr)
        sys.exit(1)

# ============================================================================
# FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
# ============================================================================
"""
1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   - main() menginisialisasi 4 data produk master acak dan akumulator shift
     (totalPelanggan, totalOmset), lalu memanggil tampilkanHeaderProgram().
   - Pola while True + break dipakai sebagai padanan do-while di C++ agar
     minimal 1 sesi pelanggan dijalankan, kemudian memeriksa konfirmasi kasir.
   - Setiap sesi memanggil layaniTransaksiPelanggan() yang membuat list
     keranjang lokal baru, memanggil tampilkanEtalase(), memvalidasi input
     melalui fungsi predikat boolean (isPilihanValid, isKuantitasValid,
     isUangKurang, isKonfirmasiValid), mencetak nota via cetakStrukBelanja(),
     dan mengembalikan tagihan bersih untuk dijumlahkan ke totalOmset.
   - Setelah kasir mengetik 0, cetakLaporanRekapitulasi() dan
     tampilkanFooterProgram() menutup shift kasir dengan aman.

2. CATATAN TEKNIS, PEMBEDA BAHASA & DEEP-DIVE FITUR PERDANA:
   - Clean Main Architecture & Separation of Concerns (SoC):
     Fungsi main() dijaga tetap ramping (<= 35 baris) agar hanya berperan
     sebagai konduktor alur bisnis utama, tanpa menumpuk logika validasi.
   - Pustaka sys & sys.stdin.readline() vs C++ cin >>:
     Di C++, membaca angka memakai cin >> var yang menyisakan '\n' di buffer
     dan masuk ke failbit saat diberi huruf. Pada Python, sys.stdin.readline()
     membaca satu baris teks penuh sehingga '\n' otomatis ikut terambil, dan
     mengembalikan string kosong "" secara bersih saat stream mencapai EOF.
     Konversi int(teks) yang dibungkus try...except ValueError mencegah crash
     ketika user mengetik huruf.
   - sys.stdout.reconfigure(encoding="utf-8", newline="\n"):
     Menjamin standar line-ending LF ('\n') konsisten walaupun dijalankan di
     Windows, serta sys.exit(1) menandakan status gagal fatal ke OS.
   - Format Alignment f-string (:<N dan :>N) vs <iomanip>:
     Di C++, setw() dan right mengubah state stream secara persisten sehingga
     harus di-reset ke left dan setfill(' '). Di Python, spesifikasi lebar di
     dalam f-string hanya berlaku lokal untuk satu ekspresi saja (stateless).
   - Emulasi do-while di Python:
     Python sengaja tidak menyediakan sintaks do-while. Pola while True dengan
     pengecekan kondisi keluar (if ...: break) di akhir badan loop adalah
     idiom resmi Python untuk meniru perilaku post-test loop C++.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Memakai input() tanpa menangkap EOFError saat skrip diuji via pipe/redirect
     otomatis, yang membuat program crash ketika stdin habis.
   - Membandingkan nilai dengan `if not nilai:` saat membaca input `0`, padahal
     di Python angka `0` bersifat falsy sedangkan `None` menandakan EOF! Wajib
     gunakan `if nilai is None:` untuk membedakan EOF dari angka nol.
   - Mendeklarasikan keranjang belanja sebagai list global di luar fungsi
     sehingga item pelanggan ke-1 terbawa ke pelanggan ke-2 (state leakage).
   - Menulis seluruh loop transaksi di dalam main(), sehingga melanggar batas
     Clean Main Architecture (<= 35 baris).
"""
