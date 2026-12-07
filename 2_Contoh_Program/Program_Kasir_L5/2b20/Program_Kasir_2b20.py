"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : Versi 2b20 (Append Mode CSV: Pencatatan Riwayat Transaksi Permanen)
Bahasa       : Python 3.12 (Implementasi Prosedural Modular & Array/List Paralel)
Paradigma    : Prosedural Modular + List Paralel (BELUM menggunakan OOP)
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop & Otomatisasi Cepat)
============================================================================

DESKRIPSI VERSI 2b20 (EVOLUSI DARI VERSI 2b10):
Jika pada Versi 2b10 program baru bisa MEMBACA katalog dari 'katalog_master.csv',
kini pada Versi 2b20 sistem kasir Warung Makmur Jaya naik level menjadi sistem
pembukuan persisten yang mampu MENULIS riwayat penjualan ke disk secara permanen:
1. Persistensi Transaksi (Append Mode File I/O - mode "a"):
   Setiap transaksi sah yang sudah lunas langsung ditulis ke akhir berkas
   'riwayat_transaksi.csv' menggunakan prosedur 'catat_riwayat_transaksi_ke_csv()'
   tanpa menimpa transaksi pelanggan sebelumnya.
2. Auto-Header CSV Generation:
   Program mengecek apakah 'riwayat_transaksi.csv' sudah ada dan berukuran > 0 byte.
   Jika belum ada atau masih kosong, baris header 11 kolom otomatis ditulis di awal
   berkas; jika sudah ada isinya, baris transaksi baru langsung disambung (append).
3. Itemized Transaction Log (11 Kolom Baseline):
   Setiap item barang dalam keranjang dicatat sebagai satu baris CSV lengkap
   dengan metadata transaksi (nomor, waktu deterministik, kode, nama, kategori,
   qty, harga satuan, subtotal, total transaksi, uang bayar, dan kembalian).
4. Defensive Input & File Guarding:
   Melindungi program dari berkas katalog hilang/kosong (exit code 1 via sys.exit),
   pilihan menu tidak valid, checkout keranjang kosong, kuantitas <= 0, overstock,
   serta uang tunai kurang bayar.
5. Clean Main Architecture:
   Fungsi 'main()' tetap super ramping (<= 35 baris kode non-komentar) sebagai
   orkestrator alur tingkat tinggi.

STANDAR PENAMAAN INTERNASIONAL (PEP 8 NAMING CONVENTIONS - ATURAN 4.3):
- snake_case       : standar resmi Python (PEP 8) untuk nama fungsi, prosedur,
                     parameter, dan variabel lokal (contoh: 'muat_katalog_dari_csv',
                     'total_tagihan_bersih').
- UPPER_SNAKE_CASE : standar industri Python untuk konstanta tetap di level modul/fungsi
                     (contoh: 'KAPASITAS_MAX', 'KAPASITAS_KERANJANG').
- Catatan Kompromi Aturan 12 vs Aturan 4.3:
  Lima variabel template identitas di dalam 'main()' sengaja memakai gaya camelCase
  ('namaPengembang', 'namaMahasiswa', 'npmMahasiswa', 'kelasMahasiswa',
  'versiProgram') agar selaras dengan kontrak template watermarking Aturan 12
  lintas 9 bahasa sehingga mahasiswa dapat langsung mengedit nilainya tanpa ragu.

JEMBATAN TRANSISI KONSEPTUAL MENUJU PBO & KOMPARASI C++ (ATURAN 13):
- Berbeda dari C++ yang bersifat statically typed (wajib tulis 'int', 'string',
  'bool'), Python bersifat dynamically typed sehingga tipe data ditentukan saat
  runtime tanpa deklarasi tipe eksplisit di depan nama variabel.
- Baik C++ maupun Python sama-sama memperbolehkan penulisan fungsi 'main()' secara
  langsung tanpa pembungkus pembentuk objek (berbeda dengan Java/C# yang sejak
  baris pertama secara sintaks mewajibkan pembungkus luar).
- Perintah I/O 'print()' di Python adalah padanan langsung dari 'cout <<' di C++,
  sedangkan list paralel yang berdiri sendiri di versi ini kelak akan berevolusi
  menjadi Atribut milik objek dan fungsi independen menjadi Method pada Seri 3a.

METODE EVALUASI MISSING CODE (ATURAN 9):
- Katalog acuan dosen HANYA memuat 4 item acak dari 'katalog_master.csv'
  (BRG14, BRG09, BRG06, BRG19) dan sengaja menghilangkan atribut satuan.
- Mahasiswa bertugas memperluas katalog menjadi 10 item acak beserta kolom
  satuan, menambahkan fitur void item/diskon/audit stok kritis, serta
  membuat prosedur pencatatan riwayat 12 kolom berakhiran NPM masing-masing.
============================================================================
"""

import os   # First-Introduction (Aturan 21): Modul sistem berkas untuk cek keberadaan & ukuran file CSV
import sys  # First-Introduction (Aturan 21): Modul sistem runtime untuk baca stdin aman & sys.exit(1) saat galat


# ============================================================================
# BAGIAN 1: PROSEDUR DEKORASI, FORMAT RUPIAH & WATERMARKING IDENTITAS
# ============================================================================

# Mencetak garis pembatas terminal; operator '*' pada string menggantikan loop 'for' di C++.
def cetak_garis_pemisah(karakter, panjang):
    print(karakter * panjang)  # Padanan 'cout <<' di C++ untuk mencetak sebaris karakter berulang


# Mengubah angka integer menjadi teks ribuan bertitik ala Rupiah (contoh: 61500 -> "61.500").
def format_rupiah(nominal):
    if nominal == 0:
        return "0"
    negatif = nominal < 0
    nilai = -nominal if negatif else nominal
    digit = str(nilai)  # Padanan 'to_string(nilai)' di C++
    hasil = ""
    hitung = 0

    # Sisipkan titik setiap 3 digit dari kanan ke kiri agar nominal harga mudah dibaca kasir.
    for i in range(len(digit) - 1, -1, -1):
        if hitung > 0 and hitung % 3 == 0:
            hasil = "." + hasil
        hasil = digit[i] + hasil
        hitung += 1
    return ("-" + hasil) if negatif else hasil


# Menampilkan spanduk header resmi Warung Makmur Jaya beserta identitas lengkap (Aturan 12).
def tampilkan_header_program(nama_pengembang, nama_mahasiswa, npm_mahasiswa, kelas_mahasiswa, versi_program):
    cetak_garis_pemisah("=", 80)
    print(f"         WARUNG MAKMUR JAYA - SISTEM KASIR RETAIL MODULAR ({versi_program})")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026")
    cetak_garis_pemisah("-", 80)
    print(f"   Pengembang : {nama_pengembang}")
    print(f"   Mahasiswa  : {nama_mahasiswa}")
    print(f"   NPM        : {npm_mahasiswa}")
    print(f"   Kelas      : {kelas_mahasiswa}")
    print(f"   Versi      : {versi_program}")
    cetak_garis_pemisah("=", 80)


# Menampilkan spanduk footer penutup program beserta re-verifikasi watermark identitas (Aturan 12).
def tampilkan_footer_program(nama_pengembang, nama_mahasiswa, npm_mahasiswa, kelas_mahasiswa, versi_program):
    print()
    cetak_garis_pemisah("=", 80)
    print("          SESI KASIR SELESAI - TERIMA KASIH ATAS DEDIKASI HARI INI")
    print("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung (UTI)")
    print("             Layanan Pelanggan WhatsApp Resmi: 0811-7200-2026")
    cetak_garis_pemisah("-", 80)
    print(f"   Pengembang : {nama_pengembang}")
    print(f"   Mahasiswa  : {nama_mahasiswa}")
    print(f"   NPM        : {npm_mahasiswa}")
    print(f"   Kelas      : {kelas_mahasiswa}")
    print(f"   Versi      : {versi_program}")
    cetak_garis_pemisah("=", 80)


# Menampilkan tabel katalog etalase aktif dari list paralel di RAM (ljust() adalah padanan setw()+left di C++).
def tampilkan_etalase(kode, nama, kategori, harga, stok, jumlah_master):
    print()
    cetak_garis_pemisah("-", 80)
    print("                     KATALOG ETALASE PRODUK TOKO AKTIF")
    cetak_garis_pemisah("-", 80)
    print(
        f"{'No'.ljust(5)}"
        f"{'Kode'.ljust(7)}"
        f"{'Nama Produk'.ljust(34)}"
        f"{'Kategori'.ljust(14)}"
        f"{'Stok'.ljust(7)}"
        f"{'Harga Satuan'.ljust(13)}"
    )
    cetak_garis_pemisah("-", 80)

    for i in range(jumlah_master):
        print(
            f"{str(i + 1).ljust(5)}"
            f"{kode[i].ljust(7)}"
            f"{nama[i].ljust(34)}"
            f"{kategori[i].ljust(14)}"
            f"{str(stok[i]).ljust(7)}"
            f"Rp {format_rupiah(harga[i])}"
        )
    cetak_garis_pemisah("-", 80)


# ============================================================================
# BAGIAN 2: OPERASI BERKAS CSV (READ INGESTI & APPEND MODE TRANSACTION LOG)
# ============================================================================

# Membaca master katalog dari berkas CSV ke list paralel RAM; mengembalikan -1 jika berkas gagal dibuka.
def muat_katalog_dari_csv(nama_berkas, kode, nama, kategori, harga, stok, kapasitas_maksimal):
    print(f"[INFO SISTEM] Membuka berkas master: {nama_berkas} ...")

    try:
        # Di Python, 'with open(..., "r")' otomatis menutup berkas (padanan ifstream + close() di C++).
        with open(nama_berkas, "r", encoding="utf-8") as berkas:
            baris_pertama = berkas.readline()
            if baris_pertama == "":
                print("[PERINGATAN] Berkas master kosong tanpa konten!")
                return 0

            jumlah = 0
            for baris in berkas:
                if jumlah >= kapasitas_maksimal:
                    break
                baris_bersih = baris.strip(" \t\r\n")
                if not baris_bersih:
                    continue

                bagian = baris_bersih.split(",")
                if len(bagian) >= 5:
                    try:
                        str_kode = bagian[0].strip(" \t\r\n")
                        str_nama = bagian[1].strip(" \t\r\n")
                        str_kategori = bagian[2].strip(" \t\r\n")
                        val_harga = int(bagian[3].strip(" \t\r\n"))
                        val_stok = int(bagian[4].strip(" \t\r\n"))

                        kode.append(str_kode)
                        nama.append(str_nama)
                        kategori.append(str_kategori)
                        harga.append(val_harga)
                        stok.append(val_stok)
                        jumlah += 1
                    except ValueError:
                        print(f"[PERINGATAN] Melewati baris katalog tidak valid: {baris_bersih}")
    except OSError:
        print(f"[GALAT FATAL] Berkas '{nama_berkas}' tidak ditemukan atau tidak dapat dibuka!")
        return -1

    print(f"[INFO SISTEM] Berhasil memuat {jumlah} produk aktif ke dalam memori kerja (RAM).")
    return jumlah


# Fitur Baru 2b20: Mencatat setiap item transaksi lunas secara APPEND MODE ("a") ke berkas CSV persisten.
def catat_riwayat_transaksi_ke_csv(nama_berkas, no_transaksi, waktu,
                                   kode_keranjang, nama_keranjang,
                                   kategori_keranjang, qty_keranjang,
                                   harga_keranjang, subtotal_keranjang,
                                   jumlah_item_keranjang, total_tagihan,
                                   uang_bayar, kembalian):
    # Cek apakah berkas sudah ada dan berukuran > 0 byte agar header CSV tidak tertulis ganda.
    berkas_sudah_ada = os.path.isfile(nama_berkas) and os.path.getsize(nama_berkas) > 0

    try:
        # Mode "a" + newline="\n" di Python adalah padanan 'std::ios::app' di C++ agar EOL tetap LF (\n).
        with open(nama_berkas, "a", encoding="utf-8", newline="\n") as berkas:
            # Auto-Header Generation: tulis baris judul 11 kolom hanya ketika berkas baru dibuat/masih kosong.
            if not berkas_sudah_ada:
                berkas.write(
                    "no_transaksi,waktu,kode_barang,nama_barang,kategori,qty,"
                    "harga_satuan,subtotal,total_transaksi,uang_bayar,kembalian\n"
                )

            # Serialisasi tiap item keranjang sebagai satu baris transaksi mandiri (Itemized Transaction Log).
            for i in range(jumlah_item_keranjang):
                berkas.write(
                    f"{no_transaksi},"
                    f"{waktu},"
                    f"{kode_keranjang[i]},"
                    f"{nama_keranjang[i]},"
                    f"{kategori_keranjang[i]},"
                    f"{qty_keranjang[i]},"
                    f"{harga_keranjang[i]},"
                    f"{subtotal_keranjang[i]},"
                    f"{total_tagihan},"
                    f"{uang_bayar},"
                    f"{kembalian}\n"
                )

            berkas.flush()  # Pastikan buffer RAM langsung disinkronkan ke disk (padanan berkas.flush() C++)
    except OSError:
        print(f"[PERINGATAN SISTEM] Gagal membuka berkas '{nama_berkas}' untuk mencatat riwayat!")
        return

    print(f"[INFO SISTEM] Riwayat transaksi #{no_transaksi} berhasil disimpan permanen ke berkas '{nama_berkas}'.")


# ============================================================================
# BAGIAN 3: FUNGSI KALKULASI, WAKTU DETERMINISTIK & PREDIKAT VALIDASI
# ============================================================================

# Menghitung subtotal harga per baris item belanja.
def hitung_subtotal(harga, kuantitas):
    return harga * kuantitas


# Menghitung uang kembalian tunai pelanggan.
def hitung_kembalian(total_tagihan, uang_bayar):
    return uang_bayar - total_tagihan


# Mengembalikan timestamp deterministik sesuai spesifikasi pengujian Warung Makmur Jaya 2b20.
def dapatkan_waktu_sistem():
    return "17-11-2026 10:30:00"


# Memastikan nomor menu berada dalam rentang 0 (selesai) sampai jumlah_master.
def is_pilihan_atau_selesai_valid(pilihan, jumlah_master):
    return 0 <= pilihan <= jumlah_master


# Memastikan kuantitas pembelian minimal 1 unit (menolak nol atau negatif).
def is_kuantitas_valid(kuantitas):
    return kuantitas > 0


# Memastikan stok di RAM masih mencukupi untuk memenuhi jumlah pembelian konsumen.
def is_stok_cukup(stok_tersedia, kuantitas_beli):
    return kuantitas_beli <= stok_tersedia


# Memastikan uang pembayaran konsumen belum lunas apabila masih kurang dari total tagihan.
def is_uang_kurang(total_tagihan, uang_bayar):
    return uang_bayar < total_tagihan


# Memastikan pilihan konfirmasi menu lanjut/tutup hanya menerima angka 0 atau 1.
def is_konfirmasi_valid(pilihan):
    return pilihan in (0, 1)


# Membaca satu input integer secara aman agar teks non-angka atau EOF tidak membuat program crash.
def baca_angka_aman():
    while True:
        baris = sys.stdin.readline()  # Mengembalikan "" pada EOF (berbeda dari "\n" saat user tekan Enter)
        if baris == "":
            return False, 0, True
        teks = baris.strip()
        if teks == "":
            # Lewati baris kosong agar perilaku identik dengan 'cin >> hasil' di C++
            continue
        try:
            return True, int(teks), False
        except ValueError:
            return False, 0, False


# Menanyakan kepada kasir apakah masih ada pelanggan berikutnya (1: Ya, 0: Tutup Kasir).
def konfirmasi_lanjut_sesi():
    # Python tidak punya 'do-while' seperti C++, sehingga kita memakai pola 'while True ... break'.
    while True:
        print("\n>>> Apakah Ingin Melayani Pelanggan Berikutnya? (1: Ya / 0: Tutup Kasir): ", end="")
        sukses, pilihan, is_eof = baca_angka_aman()
        if not sukses:
            if is_eof:
                return False
            pilihan = -1
        if not is_konfirmasi_valid(pilihan):
            print("[PERINGATAN] Masukan tidak valid! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).")
        if is_konfirmasi_valid(pilihan):
            return pilihan == 1


# ============================================================================
# BAGIAN 4: PROSEDUR MUTASI STOK, CETAK STRUK & REKAPITULASI SHIFT
# ============================================================================

# Mengurangi sisa stok master di RAM secara in-place setelah transaksi pembayaran lunas.
def kurangi_stok_master(stok_master, keranjang_indeks, keranjang_qty, jumlah_item_keranjang):
    for i in range(jumlah_item_keranjang):
        idx = keranjang_indeks[i]
        stok_master[idx] -= keranjang_qty[i]


# Mencetak nota resmi struk belanja ke terminal dengan perataan ljust(42) agar simetris seperti C++.
def cetak_struk_belanja(no_pelanggan, waktu_transaksi, kasir_bertugas,
                        nama_keranjang, qty_keranjang, harga_keranjang,
                        subtotal_keranjang, jumlah_item_keranjang,
                        total_tagihan_bersih, uang_bayar, uang_kembalian):
    print()
    cetak_garis_pemisah("=", 80)
    print("                          NOTA RESMI STRUK BELANJA")
    print("                            WARUNG MAKMUR JAYA")
    print("              Jl. ZA. Pagar Alam No. 9-11, Kedaton, Bandar Lampung")
    cetak_garis_pemisah("-", 80)
    print(f"Waktu Transaksi : {waktu_transaksi} WIB")
    print(f"No. Pelanggan   : #{no_pelanggan}")
    print(f"Kasir Bertugas  : {kasir_bertugas}")
    cetak_garis_pemisah("-", 80)
    print("Rincian Belanja:")

    for i in range(jumlah_item_keranjang):
        baris_harga = f"   {qty_keranjang[i]} x Rp {format_rupiah(harga_keranjang[i])}"
        print(f"{i + 1}. {nama_keranjang[i]}")
        print(f"{baris_harga.ljust(42)}= Rp {format_rupiah(subtotal_keranjang[i])}")

    cetak_garis_pemisah("-", 80)
    print(f"{'Total Belanja Kotor'.ljust(42)}: Rp {format_rupiah(total_tagihan_bersih)}")
    print(f"{'Total Potongan Diskon'.ljust(42)}: Rp 0")
    print(f"{'TOTAL TAGIHAN BERSIH'.ljust(42)}: Rp {format_rupiah(total_tagihan_bersih)}")
    print(f"{'Uang Tunai Diterima'.ljust(42)}: Rp {format_rupiah(uang_bayar)}")
    print(f"{'Uang Kembalian Tunai'.ljust(42)}: Rp {format_rupiah(uang_kembalian)}")
    cetak_garis_pemisah("=", 80)
    print("   Terima kasih telah berbelanja di Warung Makmur Jaya!")
    print("   Barang yang sudah dibeli dapat ditukar dalam 1x24 jam dengan membawa nota ini.")
    cetak_garis_pemisah("=", 80)


# Mencetak laporan rekapitulasi omset harian dan audit sisa stok produk di akhir shift kasir.
def cetak_laporan_rekapitulasi(total_pelanggan, total_omset, waktu_tutup,
                               kode, nama, stok, jumlah_master, nama_berkas_riwayat):
    # Operator '//' melakukan pembagian bulat (integer division) seperti '/' antar int di C++.
    rata_rata = (total_omset // total_pelanggan) if total_pelanggan > 0 else 0

    print()
    cetak_garis_pemisah("=", 80)
    print("                    LAPORAN REKAPITULASI PENUTUPAN SHIFT")
    cetak_garis_pemisah("=", 80)
    print(f"{'Waktu Penutupan Kasir'.ljust(27)}: {waktu_tutup} WIB")
    print(f"{'Total Pelanggan Dilayani'.ljust(27)}: {total_pelanggan} Orang")
    print(f"{'Total Omset Penjualan'.ljust(27)}: Rp {format_rupiah(total_omset)}")
    print(f"{'Rata-rata Transaksi'.ljust(27)}: Rp {format_rupiah(rata_rata)}")
    print()
    cetak_garis_pemisah("-", 80)
    print("                 AUDIT SISA STOK PRODUK DI MEMORI KERJA (RAM)")
    cetak_garis_pemisah("-", 80)
    print(
        f"{'No'.ljust(5)}"
        f"{'Kode'.ljust(7)}"
        f"{'Nama Produk'.ljust(34)}"
        f"{'Sisa Stok'.ljust(11)}"
        f"{'Status Gudang'.ljust(23)}"
    )
    cetak_garis_pemisah("-", 80)

    for i in range(jumlah_master):
        teks_stok = f"{stok[i]} unit"
        status_gudang = "Stok Kritis" if stok[i] <= 10 else "Stok Aman"
        print(
            f"{str(i + 1).ljust(5)}"
            f"{kode[i].ljust(7)}"
            f"{nama[i].ljust(34)}"
            f"{teks_stok.ljust(11)}"
            f"{status_gudang.ljust(23)}"
        )
    cetak_garis_pemisah("-", 80)
    print(f"Catatan: Seluruh transaksi di atas telah tersimpan permanen ke '{nama_berkas_riwayat}'.")
    cetak_garis_pemisah("=", 80)


# ============================================================================
# BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI PELANGGAN
# ============================================================================

# Mengelola satu sesi transaksi konsumen hingga lunas, memotong stok RAM, cetak struk, dan append ke CSV.
def layani_transaksi_pelanggan(no_pelanggan, kode, nama, kategori, harga, stok,
                               jumlah_master, nama_berkas_riwayat, nama_kasir):
    print()
    cetak_garis_pemisah("=", 80)
    print(f"                SESI TRANSAKSI KASIR - PELANGGAN #{no_pelanggan}")
    cetak_garis_pemisah("=", 80)
    tampilkan_etalase(kode, nama, kategori, harga, stok, jumlah_master)

    KAPASITAS_KERANJANG = 20
    keranjang_indeks = []
    keranjang_kode = []
    keranjang_nama = []
    keranjang_kategori = []
    keranjang_qty = []
    keranjang_harga = []
    keranjang_subtotal = []

    # Loop input produk berulang hingga kasir mengetik 0 (dan keranjang tidak kosong) atau keranjang penuh.
    while len(keranjang_indeks) < KAPASITAS_KERANJANG:
        print(
            f"\n>>> Masukkan Nomor Produk Pilihan (1-{jumlah_master}, atau 0 untuk Selesai Belanja): ",
            end="",
        )
        sukses, pilihan_nomor, is_eof = baca_angka_aman()
        if not sukses:
            if is_eof:
                break
            pilihan_nomor = -1

        if not is_pilihan_atau_selesai_valid(pilihan_nomor, jumlah_master):
            print(f"[PERINGATAN] Nomor produk tidak valid! Pilih 1-{jumlah_master} atau 0 untuk selesai.")
            continue

        if pilihan_nomor == 0:
            if len(keranjang_indeks) == 0:
                print("[PERINGATAN] Keranjang belanja masih kosong! Pilih minimal 1 barang terlebih dahulu.")
                continue
            break

        idx = pilihan_nomor - 1
        print(f"    Nama Barang Dipilih : {nama[idx]}")
        print(f"    Harga Satuan        : Rp {format_rupiah(harga[idx])}")
        print(f"    Stok Tersedia       : {stok[idx]} unit")

        if stok[idx] <= 0:
            print("[PERINGATAN] Stok produk ini habis! Silakan pilih produk lain.")
            continue

        kuantitas_beli = 0
        while True:
            print(">>> Masukkan Jumlah Kuantitas Beli: ", end="")
            sukses_qty, kuantitas_beli, is_eof_qty = baca_angka_aman()
            if not sukses_qty:
                if is_eof_qty:
                    return 0
                kuantitas_beli = 0

            if not is_kuantitas_valid(kuantitas_beli):
                print("[PERINGATAN] Kuantitas pembelian minimal 1 unit! Silakan ulangi.")
            elif not is_stok_cukup(stok[idx], kuantitas_beli):
                print(
                    f"[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: "
                    f"{stok[idx]} unit. Silakan ulangi."
                )
            else:
                break

        subtotal = hitung_subtotal(harga[idx], kuantitas_beli)
        keranjang_indeks.append(idx)
        keranjang_kode.append(kode[idx])
        keranjang_nama.append(nama[idx])
        keranjang_kategori.append(kategori[idx])
        keranjang_qty.append(kuantitas_beli)
        keranjang_harga.append(harga[idx])
        keranjang_subtotal.append(subtotal)

        print(f"    [OK] {kuantitas_beli} unit {nama[idx]} berhasil dimasukkan ke keranjang.")

    jumlah_item_keranjang = len(keranjang_indeks)
    if jumlah_item_keranjang == 0:
        return 0

    total_tagihan_bersih = sum(keranjang_subtotal)

    print()
    cetak_garis_pemisah("-", 80)
    print(f"                    TOTAL TAGIHAN PEMBELIAN: Rp {format_rupiah(total_tagihan_bersih)}")
    cetak_garis_pemisah("-", 80)

    uang_bayar = 0
    while True:
        print(">>> Masukkan Jumlah Uang Tunai Pembayaran Konsumen: Rp ", end="")
        sukses_bayar, uang_bayar, is_eof_bayar = baca_angka_aman()
        if not sukses_bayar:
            if is_eof_bayar:
                return 0
            uang_bayar = -1

        if is_uang_kurang(total_tagihan_bersih, uang_bayar):
            kekurangan = total_tagihan_bersih - uang_bayar
            print("[PERINGATAN] Uang pembayaran tidak mencukupi!")
            print(f"Kekurangan Uang : Rp {format_rupiah(kekurangan)}. Silakan masukkan nominal yang cukup.")
        else:
            break

    uang_kembalian = hitung_kembalian(total_tagihan_bersih, uang_bayar)
    waktu_transaksi = dapatkan_waktu_sistem()

    # Commit Phase: mutasi stok di RAM, cetak struk ke terminal, lalu append permanen ke berkas CSV.
    kurangi_stok_master(stok, keranjang_indeks, keranjang_qty, jumlah_item_keranjang)
    cetak_struk_belanja(
        no_pelanggan, waktu_transaksi, nama_kasir, keranjang_nama, keranjang_qty,
        keranjang_harga, keranjang_subtotal, jumlah_item_keranjang,
        total_tagihan_bersih, uang_bayar, uang_kembalian,
    )
    catat_riwayat_transaksi_ke_csv(
        nama_berkas_riwayat, no_pelanggan, waktu_transaksi,
        keranjang_kode, keranjang_nama, keranjang_kategori,
        keranjang_qty, keranjang_harga, keranjang_subtotal,
        jumlah_item_keranjang, total_tagihan_bersih, uang_bayar, uang_kembalian,
    )

    return total_tagihan_bersih


# ============================================================================
# BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ARCHITECTURE <= 35 BARIS)
# ============================================================================

def main():
    # Variabel template identitas resmi (Aturan 12) sesuai kontrak spesifikasi Versi 2b20.
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa = "Budi Santoso"
    npmMahasiswa = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram = "Versi 2b20"

    KAPASITAS_MAX = 50
    NAMA_BERKAS_KATALOG = "katalog_master.csv"
    NAMA_BERKAS_RIWAYAT = "riwayat_transaksi.csv"

    kode, nama, kategori, harga, stok = [], [], [], [], []

    tampilkan_header_program(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)

    jumlah_master = muat_katalog_dari_csv(NAMA_BERKAS_KATALOG, kode, nama, kategori, harga, stok, KAPASITAS_MAX)
    if jumlah_master <= 0:
        print("[GALAT FATAL] Katalog master tidak tersedia atau kosong. Operasional dihentikan!")
        tampilkan_footer_program(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
        sys.exit(1)

    total_pelanggan = 0
    total_omset = 0
    while True:
        total_pelanggan += 1
        total_omset += layani_transaksi_pelanggan(
            total_pelanggan, kode, nama, kategori, harga, stok,
            jumlah_master, NAMA_BERKAS_RIWAYAT, namaPengembang,
        )
        if not konfirmasi_lanjut_sesi():
            break

    cetak_laporan_rekapitulasi(
        total_pelanggan, total_omset, dapatkan_waktu_sistem(),
        kode, nama, stok, jumlah_master, NAMA_BERKAS_RIWAYAT,
    )
    tampilkan_footer_program(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)


if __name__ == "__main__":
    main()


"""
============================================================================
CATATAN TEKNIS PEDAGOGIS & DEEP-DIVE APPENDIX (STANDAR ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   [main()]
      |
      v
   [tampilkan_header_program()] --> Cetak identitas pengembang & mahasiswa
      |
      v
   [muat_katalog_dari_csv("katalog_master.csv", ...)]
      |--> Gagal / 0 produk --> Cetak galat -> tampilkan_footer_program() -> sys.exit(1)
      +-- Berhasil (> 0)    --> Muat 4 item ke list paralel RAM
      v
   [Loop while True Sesi Kasir Multi-Pelanggan]
      |--> [layani_transaksi_pelanggan()]
      |       |--> Tampilkan etalase produk dari RAM
      |       |--> Loop pilih nomor barang (tolak menu invalid & checkout keranjang kosong)
      |       |--> Validasi kuantitas (minimal 1 unit & stok cukup)
      |       |--> Hitung total & validasi uang tunai (tolak jika kurang)
      |       |--> kurangi_stok_master() -> Update stok di RAM
      |       |--> cetak_struk_belanja() -> Tampilkan struk ke terminal
      |       +--> catat_riwayat_transaksi_ke_csv() -> Append baris ke 'riwayat_transaksi.csv'
      |--> Akumulasi total_omset
      +--> konfirmasi_lanjut_sesi() (1: Ya / 0: Tutup Kasir)
      v
   [cetak_laporan_rekapitulasi()] & [tampilkan_footer_program()] --> Selesai (exit 0)

2. DEEP-DIVE FITUR BARU VERSI 2b20 (FIRST-INTRODUCTION RULE - ATURAN 21):
   - open(..., mode="a", encoding="utf-8", newline="\\n"):
     Jika mode "w" (write) akan mengosongkan seluruh isi berkas lama setiap kali
     dibuka, maka mode "a" (append) menyetel pointer tulis sistem operasi ke
     End-of-File (EOF). Parameter 'newline="\\n"' sangat krusial di OS Windows:
     tanpanya, Python otomatis menerjemahkan '\\n' menjadi '\\r\\n' (CRLF),
     sehingga ukuran byte dan hash berkas CSV akan berbeda dari baseline C++!
   - Deteksi Auto-Header via os.path.isfile() & os.path.getsize():
     Sebelum membuka stream append, program memeriksa apakah file sudah eksis
     di disk DAN ukurannya lebih besar dari 0 byte. Berkas yang belum ada atau
     berkas kosong 0 byte akan otomatis ditulis header 11 kolom di baris pertama,
     sedangkan berkas berisi riwayat lama langsung disambung tanpa header ganda.
   - Flush Buffer (berkas.flush()) & Context Manager ('with open'):
     Blok 'with' di Python menjamin berkas selalu ditutup rapi meskipun terjadi
     exception (setara RAII destructor pada std::ofstream di C++). Pemanggilan
     'flush()' memaksa sistem operasi segera menulis buffer RAM ke disk.
   - Komparasi Sintaks dengan C++ (Aturan 13):
     * C++ memakai 'std::ofstream(file, std::ios::app)', Python memakai
       'open(file, "a", encoding="utf-8", newline="\\n")'.
     * C++ memakai 'std::cout <<' & 'std::setw(N)', Python memakai 'print()' &
       '.ljust(N)'.
     * C++ memakai 'return 1;' di 'main()' untuk sinyal galat OS, Python memakai
       'sys.exit(1)'.
     * C++ memakai 'totalOmset / totalPelanggan' (integer division), Python wajib
       memakai '//' karena '/' di Python menghasilkan bilangan desimal 'float'.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa Memakai Mode "a" (Malah Memakai Mode "w"):
     Jika menulis 'open(nama_berkas, "w")', transaksi Pelanggan #2 otomatis
     menghapus catatan Pelanggan #1! Gunakan selalu mode "a" untuk log.
   - Lupa Menambahkan newline="\\n" di Windows:
     Menghasilkan akhiran baris CRLF (\\r\\n) yang tidak konsisten dengan berkas
     CSV lintas platform (Unix/C++).
   - Menggunakan '/' Alih-alih '//' untuk Rata-rata Integer:
     Di Python 3, '77500 / 2' menghasilkan '38750.0' (float), bukan '38750'
     (int), sehingga akan merusak format Rupiah menjadi '38.750.0'!
   - Memakai 'input()' Tanpa Menangani EOFError saat Pipa Stdin Berakhir:
     Memakai 'sys.stdin.readline()' jauh lebih aman untuk pengujian otomatis
     karena mengembalikan string kosong "" saat EOF alih-alih melempar EOFError.
============================================================================
"""
