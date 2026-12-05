"""
============================================================================
NAMA PROGRAM  : Program Kasir Warung Makmur Jaya
VERSI PROGRAM : Versi 2a10 (Modularisasi Prosedur Murni & Timestamp)
BAHASA        : Python 3.12
PARADIGMA     : Pemrograman Terstruktur / Prosedural (BELUM Class OOP)
============================================================================
DESKRIPSI VERSI 2a10 (EVOLUSI DARI VERSI 1d30):
1. Modularisasi Awal (Prosedur Murni Tanpa Nilai Kembali):
   Pada versi 1d30 seluruh kode masih menumpuk di dalam main(). Mulai
   versi 2a10, blok perintah berulang untuk visual & utilitas dipisahkan ke
   prosedur mandiri: tampilkan_header_program(), cetak_garis_pemisah(), dan
   tampilkan_footer_program(). Logika transaksi inti masih berada di main()
   karena materi pemecahan fungsi penuh & parameter baru hadir bertahap.
2. Jejak Waktu Transaksi (Timestamp ISO-8601):
   Memperkenalkan variabel string waktu_transaksi ("YYYY-MM-DD HH:mm:ss")
   pada struk belanja untuk keperluan audit kasir dan garansi 1x24 jam.
3. Pondasi Seri 1d yang Dipertahankan:
   - Array/list paralel statis 4 item contoh dosen (kode_barang,
     nama_barang, kategori_barang, harga_barang).
   - Keranjang belanja multi-sesi pelanggan & rekap omset harian.
   - Penjagaan masukan defensif (menu guarding & validasi uang pembayaran).
4. Metode Missing Code (Aturan 9):
   Kode dosen sengaja hanya memuat 4 produk acak non-sekuensial dan
   menghilangkan dua atribut inventaris agar dianalisis & dilengkapi
   mahasiswa pada tugas mandiri.

STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
- Mengacu pada PEP 8 (Python Enhancement Proposal 8):
  * Fungsi/prosedur & variabel kerja/lokal memakai snake_case (misal:
    kode_barang, tampilkan_header_program, total_kotor).
  * Konstanta bisnis/konfigurasi memakai UPPER_SNAKE_CASE (misal:
    NAMA_TOKO, MAX_KERANJANG, BATAS_DISKON) karena Python tidak memiliki
    kata kunci 'const', sehingga huruf kapital menjadi penanda konvensi
    bahwa nilainya tidak boleh diubah saat program berjalan.
- Catatan Kompromi Aturan 12 vs Aturan 4.3:
  Lima konstanta template identitas (namaPengembang, namaMahasiswa,
  npmMahasiswa, kelasMahasiswa, versiProgram) tetap ditulis dalam camelCase.
  Ini adalah kompromi disengaja demi keseragaman template watermark
  Aturan 12 lintas 9 bahasa agar mudah diisi mahasiswa.
============================================================================
"""

import sys  # Pustaka sistem (padanan <iostream> & return code di C++) untuk stdin/stdout & sys.exit()

# ============================================================================
# KONSTANTA GLOBAL IDENTITAS (ATURAN 12) & KONFIGURASI TOKO
# Komparasi C++: Di C++ kita memakai 'const std::string' / 'const int' yang
# dijaga compiler. Di Python tidak ada kata kunci 'const', jadi kesepakatan
# PEP 8 memakai UPPER_SNAKE_CASE sebagai penanda "jangan diubah".
# ============================================================================
namaPengembang = "Rakhmat Dedi G"
namaMahasiswa  = "Budi Santoso"
npmMahasiswa   = "22081010099"
kelasMahasiswa = "IF-26-PBO"
versiProgram   = "Versi 2a10"

NAMA_TOKO      = "WARUNG MAKMUR JAYA"
JUMLAH_BARANG  = 4       # Tepat 4 item contoh baseline dosen
MAX_KERANJANG  = 20      # Kapasitas maksimal baris keranjang per sesi
BATAS_DISKON   = 100000  # Belanja >= Rp 100.000 dapat diskon 10%
PERSEN_DISKON  = 0.10
LEBAR_GARIS    = 65      # Panjang standar garis pembatas terminal


# ============================================================================
# DEKLARASI PROSEDUR MURNI BASELINE DOSEN
# Komparasi C++:
# - Di C++ prosedur tanpa nilai kembali memakai kata kunci 'void'.
#   Di Python kita memakai 'def nama_prosedur() -> None:' (type hint None
#   menandakan prosedur hanya mencetak ke layar tanpa me-return nilai).
# - Catatan Terminologi (Aturan 13): Di tahap prosedural ini,
#   subprogram berdiri sendiri disebut Fungsi/Prosedur (belum menjadi
#   Method karena belum menempel pada sebuah Class/Objek).
# ============================================================================


def cetak_garis_pemisah() -> None:
    """Mencetak garis pemisah horizontal sepanjang 65 karakter."""
    # Komparasi C++: Di C++ harus memakai setfill('-') + setw(65) lalu reset
    # ke setfill(' '). Di Python cukup kalikan string "-" * 65!
    print("-" * LEBAR_GARIS)


def tampilkan_header_program() -> None:
    """Menampilkan banner pembuka & watermark identitas awal (Aturan 12)."""
    garis_sama = "=" * LEBAR_GARIS
    print(garis_sama)
    # f-string (f"...") adalah padanan modern yang jauh lebih ringkas dari
    # rantai operator '<<' pada std::cout di C++.
    print(f"            SISTEM KASIR {NAMA_TOKO} ({versiProgram})")
    print("   Modul Modularisasi Prosedur (void) & Jejak Waktu Transaksi")
    print(garis_sama)
    print(f"Pengembang : {namaPengembang}")
    print(f"Mahasiswa  : {namaMahasiswa} (NPM: {npmMahasiswa}) - Kelas: {kelasMahasiswa}")
    cetak_garis_pemisah()


def tampilkan_footer_program() -> None:
    """Menampilkan penutup, aturan garansi 1x24 jam, & watermark akhir."""
    garis_sama = "=" * LEBAR_GARIS
    print()
    print(garis_sama)
    print(f"        TERIMA KASIH TELAH BERBELANJA DI {NAMA_TOKO}")
    print("      Struk ini merupakan bukti sah transaksi belanja Anda.")
    print("       Barang rusak dapat ditukar maksimal 1x24 jam sejak")
    print("             waktu transaksi yang tertera pada struk.")
    print(garis_sama)
    print(f"{versiProgram} | Pengembang: {namaPengembang}")
    print(f"Dicetak oleh: {namaMahasiswa} (NPM: {npmMahasiswa}) | Kelas: {kelasMahasiswa}")
    print(garis_sama)


# ============================================================================
# FUNGSI UTAMA (MAIN ENTRY POINT)
# Komparasi C++: Python tidak mewajibkan fungsi bernama main() atau pembungkus
# class seperti Java/C#. Namun kita tetap membuat def main() agar struktur kode
# rapi, modular, dan sejajar dengan C++ baseline.
# ============================================================================
def main() -> None:
    # 1. Panggil prosedur pembuka di awal program (Aturan 12: Header Output)
    tampilkan_header_program()

    # 2. Data master inventaris warung memakai 4 list paralel (urutan acak ganjil-genap)
    #    Komparasi C++: Python bertipe dinamis (dynamically typed), jadi tipe data
    #    seperti 'std::string' atau 'long long' tidak perlu ditulis eksplisit.
    kode_barang = [
        "BRG05", "BRG14", "BRG03", "BRG20"
    ]
    nama_barang = [
        "Tepung Terigu Segitiga",
        "Deterjen Bubuk Bersih",
        "Minyak Goreng Sawit 1L",
        "Air Mineral Galon 19L"
    ]
    kategori_barang = [
        "Sembako",
        "Perlengkapan Rumah",
        "Sembako",
        "Minuman"
    ]
    harga_barang = [
        13000, 19500, 35000, 20000
    ]

    # Atribut baru Versi 2a10: Waktu transaksi standar ISO-8601 untuk jejak audit struk
    waktu_transaksi = "2026-11-09 10:30:00"

    # Akumulator rekapitulasi harian lintas sesi pelanggan
    nomor_sesi         = 0
    total_pelanggan    = 0
    total_omset_harian = 0
    lanjut_sesi        = 1

    # 3. Perulangan Multi-Sesi POS (Emulasi do-while karena Python tidak punya do-while)
    #    Komparasi C++: C++ punya 'do { ... } while (lanjutSesi == 1);'.
    #    Di Python kita memakai 'while True:' lalu memeriksa kondisi berhenti di
    #    bagian paling bawah loop dengan 'if lanjut_sesi != 1: break'.
    while True:
        nomor_sesi += 1

        # Buffer keranjang lokal per sesi: selalu di-reset ke list kosong agar data
        # pembeli sebelumnya tidak bocor ke sesi pelanggan berikutnya.
        keranjang_pilihan = []
        keranjang_qty     = []
        subtotal_item     = []
        jumlah_item       = 0

        # Tampilkan etalase produk warung memakai perulangan for + range()
        print(f"\n=== ETALASE PRODUK {NAMA_TOKO} (SESI #{nomor_sesi}) ===")
        cetak_garis_pemisah()
        # Format alignment f-string: ':<N' rata kiri (padanan std::left + setw(N)),
        # ':>N' rata kanan (padanan std::right + setw(N)).
        print(f"{'No.':<5}{'Kode':<8}{'Nama Produk':<25}{'Kategori':<20}{'Harga':>7}")
        cetak_garis_pemisah()

        for i in range(JUMLAH_BARANG):
            no_label = f"{i + 1}."
            print(
                f"{no_label:<5}{kode_barang[i]:<8}{nama_barang[i]:<25}"
                f"{kategori_barang[i]:<20}Rp {harga_barang[i]:>6}"
            )
        cetak_garis_pemisah()

        # 4. Perulangan entri barang ke keranjang belanja (while)
        lanjut_belanja = 1
        print(f"\n--- Input Belanjaan Kasir (Sesi #{nomor_sesi}) ---")

        while lanjut_belanja == 1 and jumlah_item < MAX_KERANJANG:
            sys.stdout.write(f"Pilih Nomor Barang (1-{JUMLAH_BARANG}) : ")
            sys.stdout.flush()
            baris = sys.stdin.readline()
            while baris != "" and baris.strip() == "":
                baris = sys.stdin.readline()
            if baris == "":
                sys.exit(1)  # Keluar dengan kode error 1 jika stream input terputus (EOF)

            # Validasi konversi integer (padanan std::cin.fail() di C++)
            try:
                nomor_pilihan = int(baris.strip())
            except ValueError:
                print("[Peringatan]: Masukan harus berupa angka. Nomor barang tidak valid!")
                continue

            # Validasi rentang nomor menu agar indeks list tidak keluar batas (IndexError)
            if nomor_pilihan < 1 or nomor_pilihan > JUMLAH_BARANG:
                print(f"[Peringatan]: Nomor barang tidak valid! Pilih antara 1 sampai {JUMLAH_BARANG}.")
                continue

            indeks_produk = nomor_pilihan - 1

            sys.stdout.write("Masukkan Kuantitas        : ")
            sys.stdout.flush()
            while True:
                baris = sys.stdin.readline()
                while baris != "" and baris.strip() == "":
                    baris = sys.stdin.readline()
                if baris == "":
                    sys.exit(1)
                try:
                    qty_input = int(baris.strip())
                except ValueError:
                    qty_input = 0
                if qty_input > 0:
                    break
                print("[Peringatan]: Kuantitas pembelian minimal 1 unit!")
                sys.stdout.write("Masukkan Kuantitas        : ")
                sys.stdout.flush()

            # Simpan entri valid ke slot keranjang saat ini dan hitung subtotal item
            keranjang_pilihan.append(indeks_produk)
            keranjang_qty.append(qty_input)
            subtotal_item.append(harga_barang[indeks_produk] * qty_input)
            jumlah_item += 1

            print(f"[Berhasil]: {qty_input}x {nama_barang[indeks_produk]} masuk ke keranjang!")

            # Cek apakah kapasitas buffer keranjang masih tersedia
            if jumlah_item < MAX_KERANJANG:
                sys.stdout.write("\nTambah barang lagi? (1 = Ya, 0 = Selesai) : ")
                sys.stdout.flush()
                while True:
                    baris = sys.stdin.readline()
                    while baris != "" and baris.strip() == "":
                        baris = sys.stdin.readline()
                    if baris == "":
                        sys.exit(1)
                    try:
                        lanjut_belanja = int(baris.strip())
                    except ValueError:
                        lanjut_belanja = -1
                    if lanjut_belanja == 1 or lanjut_belanja == 0:
                        break
                    print("[Peringatan]: Pilihan menu tidak valid! Ketik 1 (Ya) atau 0 (Selesai).")
                    sys.stdout.write("Tambah barang lagi? (1 = Ya, 0 = Selesai) : ")
                    sys.stdout.flush()
            else:
                print(f"[Info]: Kapasitas keranjang penuh ({MAX_KERANJANG} item).")
                lanjut_belanja = 0

        # 5. Akumulasi total kotor & evaluasi diskon belanja
        total_kotor = 0
        for i in range(jumlah_item):
            total_kotor += subtotal_item[i]

        diskon = 0
        if total_kotor >= BATAS_DISKON:
            diskon = int(total_kotor * PERSEN_DISKON)
        total_akhir = total_kotor - diskon

        print(f"\nTotal Tagihan Akhir : Rp {total_akhir}")

        # 6. Validasi pembayaran tunai (while loop hingga uang mencukupi)
        sys.stdout.write("Masukkan Uang Pembayaran (Rp) : ")
        sys.stdout.flush()
        while True:
            baris = sys.stdin.readline()
            while baris != "" and baris.strip() == "":
                baris = sys.stdin.readline()
            if baris == "":
                sys.exit(1)
            try:
                uang_bayar = int(baris.strip())
            except ValueError:
                print("[Peringatan]: Nominal uang tidak valid! Masukkan angka.")
                sys.stdout.write("Masukkan Uang Pembayaran (Rp) : ")
                sys.stdout.flush()
                continue
            if uang_bayar >= total_akhir:
                break
            print(
                f"[Peringatan]: Uang pembayaran kurang Rp {total_akhir - uang_bayar}! "
                "Silakan masukkan nominal yang cukup."
            )
            sys.stdout.write("Masukkan Uang Pembayaran (Rp) : ")
            sys.stdout.flush()

        kembalian = uang_bayar - total_akhir

        # Perbarui rekapitulasi harian setelah transaksi sah lunas
        total_pelanggan    += 1
        total_omset_harian += total_akhir

        # 7. Cetak Struk Pembelian Konsumen (lengkap dengan waktu_transaksi)
        garis_sama = "=" * LEBAR_GARIS
        print()
        print(garis_sama)
        print("                     STRUK PEMBELIAN KONSUMEN")
        print(f"                       {NAMA_TOKO}")
        print(garis_sama)
        print(f"No. Sesi        : #{nomor_sesi}")
        print(f"Waktu Transaksi : {waktu_transaksi}")
        print(f"Kasir Bertugas  : {namaMahasiswa} (NPM: {npmMahasiswa})")
        cetak_garis_pemisah()

        for i in range(jumlah_item):
            idx = keranjang_pilihan[i]
            no_item = f"{i + 1}."
            print(
                f"{no_item:<3}{nama_barang[idx]:<24}{keranjang_qty[i]:>3}"
                f" x Rp {harga_barang[idx]:>6} = Rp {subtotal_item[i]:>7}"
            )
        cetak_garis_pemisah()

        print(f"{'Total Belanja Kotor':<50}: Rp {total_kotor:>8}")
        print(f"{'Diskon Belanja (10% jika >= Rp 100000)':<50}: Rp {diskon:>8}")
        cetak_garis_pemisah()
        print(f"{'Total Tagihan Akhir':<50}: Rp {total_akhir:>8}")
        print(f"{'Uang Pembayaran':<50}: Rp {uang_bayar:>8}")
        print(f"{'Uang Kembalian':<50}: Rp {kembalian:>8}")
        print(garis_sama)

        # 8. Konfirmasi lanjut sesi pelanggan berikutnya (Menu Guarding 1/0)
        sys.stdout.write("\nLayani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ")
        sys.stdout.flush()
        while True:
            baris = sys.stdin.readline()
            while baris != "" and baris.strip() == "":
                baris = sys.stdin.readline()
            if baris == "":
                sys.exit(1)
            try:
                lanjut_sesi = int(baris.strip())
            except ValueError:
                lanjut_sesi = -1
            if lanjut_sesi == 1 or lanjut_sesi == 0:
                break
            print("[Peringatan]: Pilihan tidak valid! Ketik 1 (Ya) atau 0 (Selesai).")
            sys.stdout.write("Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Selesai) : ")
            sys.stdout.flush()

        if lanjut_sesi != 1:
            break

    # 9. Cetak Rekapitulasi Kasir Harian sebelum menutup aplikasi
    print()
    cetak_garis_pemisah()
    print("              REKAPITULASI PENJUALAN HARIAN KASIR")
    cetak_garis_pemisah()
    print(f"{'Total Pelanggan Dilayani':<45}: {total_pelanggan} transaksi")
    print(f"{'Total Omset Penjualan Harian':<45}: Rp {total_omset_harian}")
    cetak_garis_pemisah()

    # 10. Panggil prosedur penutup di akhir program (Aturan 12: Footer Output)
    tampilkan_footer_program()


# Idiom standar Python: memastikan main() hanya dijalankan jika file dieksekusi
# langsung, bukan saat di-import sebagai modul oleh file Python lain.
if __name__ == "__main__":
    main()

"""
============================================================================
LAMPIRAN CATATAN TEKNIS & PENDALAMAN (DEEP-DIVE APPENDIX - ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   [Mulai: if __name__ == "__main__" -> main()]
      |
      v
   Panggil tampilkan_header_program() -> Cetak banner + identitas Aturan 12
      |
      v
   Inisialisasi 4 list paralel (kode_barang, nama_barang, kategori_barang,
   harga_barang) + waktu_transaksi + accumulator harian
      |
      v
   +-> [Loop Sesi Pelanggan: while True ... break (emulasi do-while)]
   |      |-> Reset list keranjang sesi (keranjang_pilihan, qty, subtotal)
   |      |-> Cetak tabel etalase 4 item via loop 'for i in range(...)'
   |      |-> [Loop Keranjang: while lanjut_belanja == 1]
   |      |      |-> Input & validasi nomor barang (1..4) via try/except
   |      |      |-> Input & validasi kuantitas (minimal 1)
   |      |      |-> Simpan ke list (.append) & konfirmasi tambah barang (1/0)
   |      |-> Akumulasi total_kotor -> Evaluasi diskon 10% (>= 100000)
   |      |-> [Loop Pembayaran: while True hingga uang_bayar >= total_akhir]
   |      |-> Hitung kembalian & tambah total_pelanggan + total_omset_harian
   |      |-> Cetak Struk Belanja lengkap dengan waktu_transaksi
   |      |-> Konfirmasi lanjut sesi berikutnya (1/0) -> break jika 0
   +------+
      | (lanjut_sesi == 0)
      v
   Cetak Rekapitulasi Penjualan Harian Kasir
      |
      v
   Panggil tampilkan_footer_program() -> Cetak garansi 1x24 jam + identitas
      |
      v
   [Selesai]

2. PENDALAMAN PUSTAKA & KARAKTERISTIK BAHASA PYTHON:
   - Modul Bawaan `sys` (System-specific parameters and functions):
     Menyediakan akses langsung ke aliran standar (`sys.stdin` dan
     `sys.stdout`) serta `sys.exit(code)` untuk mengembalikan kode status ke
     sistem operasi (0 = sukses, 1 = gagal/EOF). Berbeda dengan `input()`,
     `sys.stdin.readline()` mengembalikan string kosong `""` secara eksplisit
     ketika mencapai akhir berkas (EOF), sehingga aman untuk otomasi CLI.
   - Dynamic Typing vs Static Typing (C++):
     Python menentukan tipe data objek saat runtime (tidak perlu menulis
     `std::string` atau `long long`), dan tipe integer Python mendukung
     presisi arbitrer (tidak akan overflow seperti `int` 32-bit C++).
   - Format Alignment pada f-string (`:<N` dan `:>N`):
     Tidak seperti `std::left` / `std::setfill` di C++ yang bersifat persisten
     di stream `std::cout`, perataan f-string Python hanya berlaku lokal pada
     ekspresi kurung kurawal `{...}` tersebut sehingga bebas efek samping.
   - Emulasi `do-while` dengan `while True ... break`:
     Python sengaja tidak menyediakan sintaks `do-while` karena pola
     `while True:` dengan `if kondisi: break` di akhir blok dianggap lebih
     eksplisit dan mudah dibaca (PEP 20: Explicit is better than implicit).
   - Catatan File I/O EOL (Untuk Persiapan Versi 2b):
     Pada sistem Windows, ketika kelak membuka berkas teks/CSV dengan
     `open(..., "w", newline="\n")`, parameter `newline="\n"` wajib dipakai
     agar hasil keluaran berkas konsisten memakai LF (`\n`), bukan CRLF.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Mengubah nilai input string dari `readline()` tanpa `int(...)`:
     Operasi `harga_barang[idx] * qty_input` pada string akan mengulang teks
     (misal `"2" * 3` menjadi `"222"`), bukan perkalian matematika!
   - Lupa menangani `ValueError` saat user mengetik huruf:
     `int("abc")` langsung menghentikan program dengan traceback crash jika
     tidak dibungkus blok `try ... except ValueError`.
   - Kesalahan indentasi (IndentationError):
     Python memakai spasi (standar PEP 8: 4 spasi), bukan kurung kurawal `{}`.
     Mencampur Tab dan Spasi dalam satu blok akan memicu error eksekusi.
   - Menggunakan variabel lokal di luar fungsinya:
     Variabel di dalam `def main()` hanya hidup di ruang lingkup `main()`;
     prosedur seperti `tampilkan_header_program()` hanya bisa membaca
     konstanta global atau parameter yang dikirimkan kepadanya.
============================================================================
"""
