"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi Python
Bahasa       : Python 3.12 (Keterbacaan Tinggi, Otomasi, & Rapid Development)
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop POS Modern)
============================================================================

DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
& Persistensi Data) dengan memisahkan data produk dari logika program:
1. Pemisahan Logika & Data (Separation of Concerns):
   Data master barang tidak lagi di-hardcode di dalam fungsi main(). Seluruh
   daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
2. Ingesti & Deserialisasi Berkas CSV via muat_katalog_dari_csv():
   Program membuka berkas teks CSV menggunakan context manager 'with open()',
   melewati baris header dengan 'next()', memecah kolom menggunakan modul
   bawaan 'csv', membersihkan spasi/CRLF dengan '.strip()', serta mengubah
   teks harga & stok menjadi integer di memori RAM.
3. Defensive File Guarding & Graceful Termination:
   Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
   pesan [GALAT FATAL] secara ramah dan berhenti tertib dengan sys.exit(1).
4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
   Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
   rekapitulasi shift tetap berjalan utuh dengan fungsi main() <= 35 baris.

EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
- Panduan resmi PEP 8 (Python Enhancement Proposal 8) menganjurkan:
  * snake_case       -> nama fungsi & variabel lokal (muat_katalog_dari_csv,
                        jumlah_master) agar mudah dibaca layaknya kalimat biasa.
  * UPPER_SNAKE_CASE -> konstanta konfigurasi modul (KAPASITAS_MAKSIMAL,
                        NAMA_BERKAS_CSV) sebagai penanda nilai tetap.
- Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
  Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
  kelasMahasiswa, versiProgram) tetap memakai gaya camelCase lintas 9 bahasa
  agar mahasiswa langsung mengenali slot watermark biodata dari baseline C++.

KOMPARASI SINTAKS PYTHON VS C++ (ATURAN 13):
- Output Terminal: print() di Python adalah padanan langsung dari 'cout <<'
  di C++ (secara default print() sudah otomatis menambahkan '\\n' di akhir).
- Tipe Data Dinamis: Python tidak mewajibkan deklarasi tipe eksplisit saat
  membuat variabel (dynamic typing), berbeda dari C++ yang statically typed.
  Namun type hint (seperti '-> int') tetap kita pakai agar kode jelas dibaca.
- Paradigma Prosedural Murni: Seperti C++, Python dapat langsung menulis
  fungsi 'def main():' secara prosedural tanpa pembungkus struktur OOP.
- List Mutable: List Python dilewatkan berdasarkan referensi objek, sehingga
  mutasi 'stok_master[idx] -= qty' langsung mengubah list asli di pemanggil,
  setara dengan array C++ yang decay menjadi pointer.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
diskon paritas NPM, format Rupiah, dan audit stok kritis.
============================================================================
"""

import csv  # [BARU V2b10] Pustaka standar Python untuk membaca & mengurai format baris CSV secara aman
import sys  # [BARU V2b10] Akses sistem runtime: membaca stdin terkontrol & keluar dengan sys.exit(1)

# ============================================================================
# IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
# ============================================================================
namaPengembang = "Rakhmat Dedi G"
namaMahasiswa  = "Budi Santoso"
npmMahasiswa   = "22081010099"
kelasMahasiswa = "IF-26-PBO"
versiProgram   = "Versi 2b10"

# ============================================================================
# BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (NONE PROCEDURES)
# ============================================================================


def cetak_garis_pemisah(karakter: str, panjang: int) -> None:
    """Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom."""
    # Operator '*' pada string mengulang karakter sebanyak 'panjang' tanpa loop manual seperti di C++
    print(karakter * panjang)


def tampilkan_header_program() -> None:
    """Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta identitas
    pengembang dan template biodata mahasiswa di awal eksekusi terminal."""
    cetak_garis_pemisah("=", 80)
    print("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetak_garis_pemisah("=", 80)
    print(f"MODUL PEMBELAJARAN : {versiProgram} (Ingesti Master Katalog CSV & Clean Main)")
    print(f"PENGEMBANG SISTEM  : {namaPengembang}")
    print(f"OPERATOR MAHASISWA : {namaMahasiswa} | NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa}")
    cetak_garis_pemisah("-", 80)


def tampilkan_footer_program() -> None:
    """Mencetak informasi penutup resmi dan watermark identitas di akhir program."""
    cetak_garis_pemisah("=", 80)
    print("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP")
    print("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!")
    cetak_garis_pemisah("=", 80)
    print(f"Versi Modul : {versiProgram} | Pengembang: {namaPengembang}")
    print(f"Mahasiswa   : {namaMahasiswa} (NPM: {npmMahasiswa} | Kelas: {kelasMahasiswa})")
    print("Status      : Shift Kasir Selesai & Database Buffer Dikosongkan")
    cetak_garis_pemisah("=", 80)


def tampilkan_etalase(
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    stok: list[int],
    jumlah_master: int,
) -> None:
    """Menampilkan daftar produk aktif hasil pembacaan berkas CSV dalam tabel 6 kolom.
    Catatan: Kolom satuan/ukuran sengaja dihilangkan (The Missing Code Method)."""
    print()
    cetak_garis_pemisah("-", 80)
    print("            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)")
    cetak_garis_pemisah("-", 80)
    # Format f-string '<' (rata kiri) dan '>' (rata kanan) adalah padanan dari std::left / std::right + setw() di C++
    print(f"{'No':<4}{'Kode':<9}{'Nama Produk':<34}{'Kategori':<16}{'Stok':>6}{'Harga (Rp)':>11}")
    cetak_garis_pemisah("-", 80)

    for i in range(jumlah_master):
        print(f"{i + 1:<4}{kode[i]:<9}{nama[i]:<34}{kategori[i]:<16}{stok[i]:>6}{harga[i]:>11}")
    cetak_garis_pemisah("-", 80)


# ============================================================================
# BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
# ============================================================================


def muat_katalog_dari_csv(
    nama_berkas: str,
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    stok: list[int],
    kapasitas_maksimal: int,
) -> int:
    """Padanan fungsi muatKatalogDariCSV() di C++: membaca berkas CSV ke list paralel RAM.
    Mengembalikan:
    - >= 1 : jumlah produk yang berhasil dimuat ke RAM.
    - 0    : berkas ada tetapi kosong atau tidak memiliki baris data valid.
    - -1   : berkas gagal dibuka / tidak ditemukan (Defensive File Guarding)."""
    try:
        # [BARU V2b10] 'with open(..., newline="", encoding="utf-8-sig")' otomatis menutup file & membersihkan BOM/CRLF
        with open(nama_berkas, mode="r", encoding="utf-8-sig", newline="") as berkas:
            pembaca_csv = csv.reader(berkas)  # [BARU V2b10] Parser CSV standar untuk memecah token koma per baris

            # Baca dan abaikan baris pertama (Header Row: kode,nama,kategori,harga,stok)
            header = next(pembaca_csv, None)  # [BARU V2b10] Mengambil baris header dengan aman tanpa crash jika file 0 byte
            if header is None:
                return 0  # Berkas benar-benar kosong (0 byte)

            jumlah_terbaca = 0
            for kolom in pembaca_csv:
                if jumlah_terbaca >= kapasitas_maksimal:
                    break
                # Lewati baris kosong (misal baris kosong di tengah/akhir file CSV)
                if not kolom or all(sel.strip() == "" for sel in kolom):
                    continue
                if len(kolom) < 5:
                    continue

                try:
                    # Deserialisasi: ubah teks numerik menjadi bilangan bulat integer (padanan std::stoi di C++)
                    nilai_harga = int(kolom[3].strip())
                    nilai_stok = int(kolom[4].strip())

                    kode.append(kolom[0].strip())
                    nama.append(kolom[1].strip())
                    kategori.append(kolom[2].strip())
                    harga.append(nilai_harga)
                    stok.append(nilai_stok)
                    jumlah_terbaca += 1
                except ValueError:
                    # Abaikan baris rusak yang gagal dikonversi agar program tetap tangguh
                    continue

            return jumlah_terbaca
    except OSError:  # [BARU V2b10] Tangkap galat I/O (misal FileNotFoundError / izin akses) ala Defensive File Guarding
        return -1


# ============================================================================
# BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
# ============================================================================


def hitung_subtotal(harga: int, kuantitas: int) -> int:
    """Menghitung perkalian harga satuan dengan kuantitas pembelian item."""
    return harga * kuantitas


def hitung_kembalian(total_tagihan: int, uang_bayar: int) -> int:
    """Menghitung selisih uang pembayaran tunai terhadap total tagihan bersih."""
    return uang_bayar - total_tagihan


def dapatkan_waktu_sistem() -> str:
    """Mengembalikan timestamp transaksi standar operasional untuk keseragaman uji."""
    return "16-11-2026 10:30:00"


def buat_nomor_transaksi(waktu_transaksi: str, no_pelanggan: int) -> str:
    """Membentuk ID struk berformat TRX-DDMM-XXX (contoh: TRX-1611-001)."""
    # Slicing waktu_transaksi[0:2] & [3:5] + format ':03d' menggantikan substr() dan ostringstream + setfill('0') di C++
    return f"TRX-{waktu_transaksi[0:2]}{waktu_transaksi[3:5]}-{no_pelanggan:03d}"


def is_pilihan_valid(pilihan: int, jumlah_master: int) -> bool:
    return 1 <= pilihan <= jumlah_master


def is_kuantitas_valid(kuantitas: int) -> bool:
    return kuantitas > 0


def is_stok_cukup(stok_tersedia: int, kuantitas_beli: int) -> bool:
    return kuantitas_beli <= stok_tersedia


def is_uang_kurang(total_tagihan: int, uang_bayar: int) -> bool:
    return uang_bayar < total_tagihan


def is_konfirmasi_valid(pilihan: int) -> bool:
    return pilihan in (0, 1)


def baca_bilangan_aman(label_prompt: str, nilai_fallback: int) -> int:
    """Helper input numerik defensif agar huruf/simbol/EOF tidak membuat program crash."""
    sys.stdout.write(label_prompt)
    sys.stdout.flush()
    baris = sys.stdin.readline()
    if baris == "":
        return nilai_fallback
    try:
        return int(baris.strip())
    except ValueError:
        return nilai_fallback


def minta_konfirmasi_lanjut_sesi() -> int:
    """Meminta konfirmasi kasir (1: Ya / 0: Tutup Kasir) dengan validasi berulang."""
    # Python tidak memiliki sintaks 'do-while' bawaan seperti C++, sehingga kita emulasikan dengan 'while True' + 'break'
    while True:
        lanjut = baca_bilangan_aman("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", -1)
        if is_konfirmasi_valid(lanjut):
            return lanjut
        print("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).")


# ============================================================================
# BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
# ============================================================================


def kurangi_stok_master(
    stok_master: list[int],
    keranjang_indeks: list[int],
    keranjang_qty: list[int],
    jumlah_item_keranjang: int,
) -> None:
    """Memutasi sisa stok pada list master di RAM secara in-place setelah lunas."""
    for i in range(jumlah_item_keranjang):
        idx = keranjang_indeks[i]
        stok_master[idx] -= keranjang_qty[i]


def cetak_laporan_rekapitulasi(
    total_pelanggan: int,
    total_omset: int,
    waktu_tutup: str,
    kode: list[str],
    nama: list[str],
    stok: list[int],
    jumlah_master: int,
) -> None:
    """Mencetak laporan penutupan shift kasir, total omset, serta audit stok akhir."""
    print()
    cetak_garis_pemisah("=", 80)
    print("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR")
    print("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT")
    cetak_garis_pemisah("=", 80)
    print(f"{'Waktu Penutupan Kasir':<35}: {waktu_tutup} WIB")
    print(f"{'Operator Kasir Bertugas':<35}: {namaMahasiswa} (NPM: {npmMahasiswa})")
    print(f"{'Total Pelanggan Dilayani':<35}: {total_pelanggan} Orang")
    print(f"{'Total Omset Penjualan Bersih':<35}: Rp {total_omset}")
    cetak_garis_pemisah("-", 80)
    # Operator '//' melakukan pembagian bilangan bulat (integer division) seperti operator '/' pada int di C++
    rata_rata = (total_omset // total_pelanggan) if total_pelanggan > 0 else 0
    print(f"{'Rata-rata Transaksi / Pelanggan':<35}: Rp {rata_rata}")
    print(f"{'Status Kas Laci Transaksi':<35}: BALANCE / COCOK SESUAI SISTEM")
    cetak_garis_pemisah("-", 80)
    print("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:")
    for i in range(jumlah_master):
        status_kritis = " [STATUS: STOK KRITIS!]" if stok[i] <= 10 else ""
        print(f"- {kode[i]}: {nama[i]:<30} : Sisa {stok[i]} unit{status_kritis}")
    cetak_garis_pemisah("=", 80)


# ============================================================================
# BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
# ============================================================================


def layani_transaksi_pelanggan(
    no_pelanggan: int,
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    stok: list[int],
    jumlah_master: int,
) -> int:
    """Mengelola satu siklus transaksi konsumen: memilih barang, validasi stok,
    pembayaran tunai dengan guarding uang kurang, mutasi stok di RAM, dan struk."""
    print()
    cetak_garis_pemisah("=", 80)
    print(f"                   PELAYANAN TRANSAKSI KONSUMEN #{no_pelanggan}")
    cetak_garis_pemisah("=", 80)

    KAPASITAS_KERANJANG = 10
    keranjang_indeks: list[int] = []
    keranjang_qty: list[int] = []
    keranjang_subtotal: list[int] = []
    tambah_barang_lagi = 1

    while tambah_barang_lagi == 1:
        tampilkan_etalase(kode, nama, kategori, harga, stok, jumlah_master)

        # Guarding nomor pilihan barang dalam etalase
        while True:
            pilihan_nomor = baca_bilangan_aman(f"Pilih Nomor Barang (1 - {jumlah_master}): ", -1)
            if is_pilihan_valid(pilihan_nomor, jumlah_master):
                break
            print("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.")

        idx = pilihan_nomor - 1

        # Guarding kuantitas positif dan kecukupan stok fisik di rak
        while True:
            kuantitas_beli = baca_bilangan_aman("Masukkan Kuantitas Pembelian (unit > 0): ", -1)
            if not is_kuantitas_valid(kuantitas_beli):
                print("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.")
            elif not is_stok_cukup(stok[idx], kuantitas_beli):
                print(f"[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: {stok[idx]} unit. Silakan ulangi.")
            else:
                break

        subtotal = hitung_subtotal(harga[idx], kuantitas_beli)
        keranjang_indeks.append(idx)
        keranjang_qty.append(kuantitas_beli)
        keranjang_subtotal.append(subtotal)

        print(f">> {nama[idx]} ({kuantitas_beli} unit) berhasil ditambahkan ke keranjang.")

        if len(keranjang_indeks) < KAPASITAS_KERANJANG:
            while True:
                tambah_barang_lagi = baca_bilangan_aman("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", -1)
                if is_konfirmasi_valid(tambah_barang_lagi):
                    break
                print("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).")
        else:
            print("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).")
            tambah_barang_lagi = 0

    total_tagihan_bersih = sum(keranjang_subtotal)

    print()
    cetak_garis_pemisah("-", 80)
    print(f"TOTAL TAGIHAN BELANJA PELANGGAN #{no_pelanggan} : Rp {total_tagihan_bersih}")
    cetak_garis_pemisah("-", 80)

    # Guarding uang bayar tunai agar tidak kurang dari tagihan
    while True:
        uang_bayar = baca_bilangan_aman("Masukkan Nominal Uang Bayar Tunai (Rp): ", 0)
        if not is_uang_kurang(total_tagihan_bersih, uang_bayar):
            break
        selisih_kurang = total_tagihan_bersih - uang_bayar
        print(f"[PERINGATAN] Uang pembayaran kurang sebesar Rp {selisih_kurang}! Transaksi belum dapat diselesaikan.")

    uang_kembalian = hitung_kembalian(total_tagihan_bersih, uang_bayar)

    # Commit Phase: kurangi stok master di RAM setelah pembayaran sah dan lunas
    kurangi_stok_master(stok, keranjang_indeks, keranjang_qty, len(keranjang_indeks))

    waktu_transaksi = dapatkan_waktu_sistem()
    nomor_transaksi = buat_nomor_transaksi(waktu_transaksi, no_pelanggan)

    # Cetak nota struk pembelian konsumen
    print()
    cetak_garis_pemisah("=", 80)
    print("                    STRUK BELANJA WARUNG MAKMUR JAYA")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung")
    print("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026")
    cetak_garis_pemisah("-", 80)
    print(f"{'No. Transaksi':<20}: {nomor_transaksi}")
    print(f"{'Waktu Transaksi':<20}: {waktu_transaksi} WIB")
    print(f"{'Kasir Melayani':<20}: {namaMahasiswa} (NPM: {npmMahasiswa})")
    cetak_garis_pemisah("-", 80)
    print(f"{'No':<4}{'Nama Barang':<35}{'Qty':<8}{'Harga (Rp)':<14}{'Subtotal (Rp)':>17}")
    cetak_garis_pemisah("-", 80)

    for i, idx in enumerate(keranjang_indeks):
        print(f"{i + 1:<4}{nama[idx]:<35}{keranjang_qty[i]:<8}{harga[idx]:<14}{keranjang_subtotal[i]:>17}")

    cetak_garis_pemisah("-", 80)
    print(f"{'TOTAL TAGIHAN BERSIH':<61}{total_tagihan_bersih:>17}")
    print(f"{'UANG BAYAR TUNAI':<61}{uang_bayar:>17}")
    print(f"{'UANG KEMBALIAN':<61}{uang_kembalian:>17}")
    cetak_garis_pemisah("=", 80)
    print("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:")
    print("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).")
    print("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.")
    print("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.")
    cetak_garis_pemisah("=", 80)

    return total_tagihan_bersih


# ============================================================================
# BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
# ============================================================================


def main() -> None:
    KAPASITAS_MAKSIMAL = 20
    kode_barang: list[str] = []
    nama_barang: list[str] = []
    kategori_barang: list[str] = []
    harga_barang: list[int] = []
    stok_barang: list[int] = []
    NAMA_BERKAS_CSV = "katalog_master.csv"

    tampilkan_header_program()

    print(f"[INFO SISTEM] Membuka berkas master: {NAMA_BERKAS_CSV} ...")
    jumlah_master = muat_katalog_dari_csv(
        NAMA_BERKAS_CSV, kode_barang, nama_barang, kategori_barang, harga_barang, stok_barang, KAPASITAS_MAKSIMAL
    )
    if jumlah_master <= 0:
        print(f"[GALAT FATAL] Berkas '{NAMA_BERKAS_CSV}' tidak ditemukan atau kosong!")
        tampilkan_footer_program()
        sys.exit(1)  # [BARU V2b10] Terminasi tertib dengan exit code 1 agar OS/skrip tahu ada galat fatal
    print(f"[INFO SISTEM] Berhasil memuat {jumlah_master} produk aktif ke dalam memori kerja (RAM).")

    total_pelanggan_dilayani = 0
    total_omset_harian = 0
    lanjut_sesi_kasir = 1

    while lanjut_sesi_kasir == 1:
        total_pelanggan_dilayani += 1
        total_omset_harian += layani_transaksi_pelanggan(
            total_pelanggan_dilayani, kode_barang, nama_barang, kategori_barang, harga_barang, stok_barang, jumlah_master
        )
        lanjut_sesi_kasir = minta_konfirmasi_lanjut_sesi()

    cetak_laporan_rekapitulasi(
        total_pelanggan_dilayani, total_omset_harian, dapatkan_waktu_sistem(), kode_barang, nama_barang, stok_barang, jumlah_master
    )
    tampilkan_footer_program()


if __name__ == "__main__":
    main()

# ============================================================================
# FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
# ============================================================================
"""
1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
   [Titik Masuk: main()]
         |
         +--> Inisialisasi List Paralel Kosong (kode, nama, kategori, harga, stok)
         +--> tampilkan_header_program() [Cetak identitas & watermark]
         +--> muat_katalog_dari_csv("katalog_master.csv", ...)
         |         |
         |         +--[Berkas Hilang / Kosong (<= 0)]
         |         |     +--> Cetak [GALAT FATAL]
         |         |     +--> tampilkan_footer_program()
         |         |     +--> sys.exit(1) (Graceful Termination)
         |         |
         |         +--[Sukses (> 0)]
         |               +--> Info jumlah produk termuat ke RAM
         |               +--> [WHILE MULTI-SESI KASIR]:
         |                         +--> layani_transaksi_pelanggan(...)
         |                         |      +--> tampilkan_etalase()
         |                         |      +--> Validasi nomor, qty, & stok
         |                         |      +--> Validasi pembayaran tunai
         |                         |      +--> kurangi_stok_master() in-place
         |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
         |                         |      +--> RETURN total_tagihan_bersih
         |                         +--> Akumulasi total_omset_harian
         |                         +--> minta_konfirmasi_lanjut_sesi()
         +--> cetak_laporan_rekapitulasi(...) [Audit omset & sisa stok akhir]
         +--> tampilkan_footer_program()
         +--> [Selesai Normal: Exit Code 0]

2. DEEP-DIVE PUSTAKA BARU & PEMBEDA BAHASA PYTHON VS C++ (ATURAN 21):
   - Modul 'csv' (Comma-Separated Values Parser):
     Berbeda dari C++ yang memaksa kita membungkus string ke 'std::stringstream'
     lalu memanggil 'std::getline(..., ",")' berkali-kali, Python menyediakan
     modul standar 'csv' di pustaka bawaan. 'csv.reader(berkas)' secara otomatis
     mengubah setiap baris menjadi list string Python sehingga akses kolom sangat
     ringkas ('kolom[0]', 'kolom[3]').
   - Context Manager 'with open(..., newline="", encoding="utf-8-sig")':
     Di C++, programmer wajib memanggil 'berkas.close()' secara manual. Di Python,
     blok 'with' menjamin file descriptor langsung ditutup oleh runtime begitu
     eksekusi keluar dari blok (bahkan jika terjadi error di tengah jalan).
     Parameter 'newline=""' direkomendasikan dokumentasi resmi Python untuk
     modul csv agar penanganan CRLF ('\\r\\n') Windows tidak berantakan, sementara
     'encoding="utf-8-sig"' otomatis membuang UTF-8 BOM bila file berasal dari Excel.
   - Modul 'sys' & 'sys.exit(1)':
     Di C++, mengembalikan 'return 1;' dari 'int main()' langsung memberi sinyal
     gagal ke sistem operasi. Di Python, fungsi 'main()' bertipe 'None', sehingga
     kita menggunakan 'sys.exit(1)' (melempar SystemExit(1)) agar terminal/skrip
     mendeteksi kode keluar non-zero saat berkas CSV gagal dimuat.
   - Exception Handling ('try ... except OSError / ValueError'):
     Padanan dari 'try ... catch (const exception&)' di C++. Dengan memisahkan
     'OSError' (file hilang/izin ditolak) dan 'ValueError' (konversi 'int()' gagal),
     pesan galat tetap informatif tanpa menghentikan aplikasi secara kasar.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa Melewati Baris Header CSV:
     Jika baris pertama ("kode,nama,kategori,harga,stok") tidak dilewati dengan
     'next(pembaca_csv, None)', maka baris header akan ikut terbaca oleh loop
     dan memicu 'ValueError' saat 'int("harga")' dijalankan.
   - Menggunakan Pembagian '/' Biasa untuk Rata-Rata:
     Di Python 3, operator '/' selalu menghasilkan float (misal 89500.0),
     sedangkan di C++ 'int / int' menghasilkan integer (89500). Wajib memakai
     floor division '//' agar format angka rekapitulasi presisi tanpa desimal '.0'.
   - Memanggil 'input()' Tanpa Menangani EOFError / ValueError:
     Saat program dijalankan via redirection/piping stdin dan aliran input habis,
     'input()' akan melempar 'EOFError'. Menggunakan 'sys.stdin.readline()'
     yang mengembalikan string kosong "" saat EOF membuat perilaku fallback
     lebih stabil dan konsisten lintas sistem operasi.
   - Mengembalikan Exit Code 0 Saat File CSV Hilang:
     Sekadar memanggil 'return' dari 'main()' membuat Python keluar dengan kode 0
     (sukses). Selalu panggil 'sys.exit(1)' pada skenario galat fatal I/O.
"""
