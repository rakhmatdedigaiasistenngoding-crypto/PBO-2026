"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : Versi 1d21 (Fast-Key Numpad 1/0 & Menu Guarding via while-loop) - Edisi Python
Bahasa       : Python 3.12 (Pembanding Sintaks C++ Baseline)
Target UI    : CustomTkinter / PyQt / Flet (Desktop Cepat & Otomatisasi)
============================================================================

DESKRIPSI VERSI 1d21:
Pada versi ini, sistem kasir Warung Makmur Jaya dioptimalkan untuk kecepatan
kerja operator kasir satu tangan pada keyboard angka (Numpad Mode):
1. Mengganti konfirmasi teks 'Y'/'T' (Versi 1d20) menjadi sentinel numerik
   biner '1' (Ya) dan '0' (Selesai) agar input tetap di tombol angka.
2. Menambahkan pengaman menu (Menu Guarding) via perulangan:
   'while lanjut_belanja != 1 and lanjut_belanja != 0:' untuk menolak angka
   selain 1 dan 0 secara berulang hingga valid.
3. Mempertahankan validasi kuantitas positif ('while qty_input <= 0:') dan
   validasi pembayaran kurang ('while uang_bayar < total_tagihan_akhir:').
4. Menjaga keamanan aliran input ('sys.stdin.readline()') terhadap input
   non-numerik dan kondisi EOF (End-Of-File).

STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - PEP 8 PYTHON):
- Variabel lokal, parameter, & fungsi : snake_case (contoh: lanjut_belanja,
  nomor_pilihan, total_belanja_kotor, baca_angka). Berbeda dengan C++ yang
  umum memakai camelCase.
- Konstanta konfigurasi               : UPPER_SNAKE_CASE (contoh: JUMLAH_MASTER,
  MAX_KERANJANG, BATAS_DISKON). Sama seperti konvensi konstanta di C++.
- Nama Class (mulai Versi 3a)         : PascalCase / CapWords (belum dipakai
  pada versi prosedural ini).
- Kompromi Template Aturan 12 vs 4.3  : Variabel identitas template
  (namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
  sengaja mempertahankan gaya camelCase agar seragam sebagai slot biodata
  lintas 9 bahasa pemrograman (Aturan 12).

CATATAN PARADIGMA & TRANSISI PBO (ATURAN 2 & 13):
- Program ini masih menggunakan paradigma PROSEDURAL (belum memakai Class
  atau Object OOP!). Berbeda dengan Java yang wajib membungkus kode dalam
  class sejak awal, Python—sama seperti C++—memungkinkan penulisan fungsi
  prosedural independen ('baca_angka' dan 'main') secara langsung.
- Data master disimpan dalam struktur list paralel (bukan atribut objek),
  dan 'baca_angka' adalah fungsi prosedural biasa, bukan method milik objek.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
- Contoh dosen hanya memuat 4 barang acak gabungan ganjil & genap
  (BRG06, BRG17, BRG04, BRG09) dengan urutan non-sekuensial.
- Atribut stok gudang dan satuan ukuran SENGAJA DIHILANGKAN agar mahasiswa
  melengkapinya untuk 10 barang dengan akhiran '_NPM' pada tugas mandiri.
============================================================================
"""

import sys  # Aturan 21: Pustaka sistem bawaan Python untuk membaca stdin (readline) & keluar program (sys.exit), padanan <iostream>/<cstdlib> di C++


def baca_angka() -> tuple[bool, int, bool]:
    """
    Fungsi prosedural pembantu untuk membaca bilangan bulat dari terminal secara aman.
    Mengembalikan tuple (berhasil, nilai, is_eof) agar alur utama bisa membedakan
    input huruf/simbol dengan kondisi stream tertutup (EOF).
    Catatan komparasi C++: Di C++ dipakai 'cin >> targetNilai' dengan pass-by-reference
    (int&), sedangkan di Python fungsi dapat mengembalikan beberapa nilai sekaligus (tuple).
    """
    baris = sys.stdin.readline()
    if baris == "":
        # String kosong "" (tanpa '\n') menandakan End-Of-File (EOF) pada stream stdin
        return (False, 0, True)

    teks = baris.strip()
    if not teks or not teks.isascii():
        return (False, 0, False)

    try:
        nilai = int(teks)
        return (True, nilai, False)
    except ValueError:
        # Sama seperti 'cin.clear() + cin.ignore()' di C++, blok except mencegah crash saat user mengetik huruf
        return (False, 0, False)


def main() -> None:
    # ========================================================================
    # 1. IDENTITAS TEMPLATE RESMI (ATURAN 12 - WATERMARKING HEADER & FOOTER)
    # ========================================================================
    # Komparasi C++: Python bertipe dinamis (dynamically typed), jadi tidak perlu menulis 'const string' secara eksplisit
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa  = "Budi Santoso"
    npmMahasiswa   = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram   = "Versi 1d21"

    # ========================================================================
    # 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    # ========================================================================
    # Missing Code: Atribut stok dan satuan ukuran sengaja dihilangkan.
    JUMLAH_MASTER = 4

    # Matriks list 2D [Kode SKU, Nama Produk, Kategori] untuk 4 barang master acak
    # Komparasi C++: List 2D Python setara dengan array 2D 'string katalogBarang[JUMLAH_MASTER][3]' di C++
    katalog_barang = [
        ["BRG06", "Kopi Bubuk Mantap", "Minuman"],       # No. 6 (Genap)
        ["BRG17", "Kecap Manis Kental", "Bumbu Dapur"],  # No. 17 (Ganjil)
        ["BRG04", "Telur Ayam Negeri", "Sembako"],       # No. 4 (Genap)
        ["BRG09", "Mie Instan Kari Ayam", "Makanan"],    # No. 9 (Ganjil)
    ]

    # List 1D harga satuan (dalam Rupiah) yang sejajar indeksnya dengan katalog_barang
    harga_barang = [
        11000,  # Harga BRG06 - Kopi Bubuk Mantap
        11500,  # Harga BRG17 - Kecap Manis Kental
        28000,  # Harga BRG04 - Telur Ayam Negeri
        3500,   # Harga BRG09 - Mie Instan Kari Ayam
    ]

    # ========================================================================
    # 3. HEADER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    # ========================================================================
    # Komparasi C++: Fungsi print() di Python adalah padanan langsung dari 'cout << ... << endl;' di C++
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR ({versiProgram})")
    print("Praktikum Pemrograman Berorientasi Objek 2026/2027")
    print("----------------------------------------------------------------------")
    print(f"PENGEMBANG      : {namaPengembang}")
    print(f"KELAS           : {kelasMahasiswa}")
    print(f"NPM             : {npmMahasiswa}")
    print(f"NAMA MAHASISWA  : {namaMahasiswa}")
    print("======================================================================")
    print()

    # ========================================================================
    # 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    # ========================================================================
    # Komparasi C++: f-string alignment '{teks:<24}' menggantikan manipulator 'left << setw(24)' milik <iomanip> di C++
    print("DAFTAR PRODUK PILIHAN DI ETALASE:")
    print("----------------------------------------------------------------------")
    print(f"{'No':<4}{'Kode':<8}{'Nama Produk':<24}{'Kategori':<14}Harga Satuan")
    print("----------------------------------------------------------------------")

    for i in range(JUMLAH_MASTER):
        print(
            f"{i + 1:<4}"
            f"{katalog_barang[i][0]:<8}"
            f"{katalog_barang[i][1]:<24}"
            f"{katalog_barang[i][2]:<14}"
            f"Rp {harga_barang[i]}"
        )

    print("----------------------------------------------------------------------")
    print(f"[Info]: {JUMLAH_MASTER} Produk berhasil dimuat ke etalase secara otomatis.")
    print()

    # ========================================================================
    # 5. KERANJANG BELANJA DINAMIS (NUMPAD FAST-KEY 1/0 & MENU GUARDING)
    # ========================================================================
    # Meniru buffer statis 10 item dari C++ baseline agar alur kapasitas identik
    MAX_KERANJANG = 10
    keranjang_pilihan = [0] * MAX_KERANJANG
    keranjang_qty = [0] * MAX_KERANJANG
    subtotal_item = [0] * MAX_KERANJANG

    jumlah_item_terpilih = 0
    lanjut_belanja = 1  # Sentinel numerik: 1 = lanjut isi keranjang, 0 = selesai

    print("--- INPUT TRANSAKSI KERANJANG BELANJA (NUMPAD MODE) ---")
    while lanjut_belanja == 1 and jumlah_item_terpilih < MAX_KERANJANG:
        # flush=True memastikan teks prompt langsung muncul di layar sebelum readline menunggu input
        print(f"Pilih Nomor Barang di Etalase (1-{JUMLAH_MASTER}) : ", end="", flush=True)
        ok, nomor_pilihan, is_eof = baca_angka()
        if not ok:
            if is_eof:
                print("\n[Peringatan]: Input berakhir (EOF) sebelum transaksi selesai.")
                sys.exit(1)
            print("[Peringatan]: Pilihan nomor barang harus berupa angka!\n")
        elif 1 <= nomor_pilihan <= JUMLAH_MASTER:
            # Cek apakah nomor barang berada pada rentang etalase 1..JUMLAH_MASTER
            idx = nomor_pilihan - 1

            # Validasi kuantitas positif via 'while' loop: tolak 0 atau angka negatif
            qty_input = 0
            while qty_input <= 0:
                print(f"Jumlah Beli {katalog_barang[idx][1]} : ", end="", flush=True)
                ok_qty, qty_baca, is_eof = baca_angka()
                if not ok_qty:
                    if is_eof:
                        print("\n[Peringatan]: Input berakhir (EOF) saat mengisi kuantitas.")
                        sys.exit(1)
                    qty_input = 0
                    print("[Peringatan]: Kuantitas harus berupa angka bulat minimal 1!")
                elif qty_baca <= 0:
                    qty_input = qty_baca
                    print("[Peringatan]: Kuantitas harus minimal 1!")
                else:
                    qty_input = qty_baca

            # Simpan pilihan barang & kuantitas valid ke slot buffer keranjang
            keranjang_pilihan[jumlah_item_terpilih] = idx
            keranjang_qty[jumlah_item_terpilih] = qty_input
            jumlah_item_terpilih += 1

            # Konfirmasi tambah item dengan Fast-Key Numpad 1/0 + Menu Guarding
            if jumlah_item_terpilih < MAX_KERANJANG:
                print("Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ", end="", flush=True)
                ok_menu, lanjut_baca, is_eof = baca_angka()
                if not ok_menu:
                    if is_eof:
                        print("\n[Peringatan]: Input berakhir (EOF) saat konfirmasi menu.")
                        sys.exit(1)
                    lanjut_belanja = -1  # Paksa masuk Menu Guarding agar user input ulang
                else:
                    lanjut_belanja = lanjut_baca

                # Menu Guarding: tahan alur selama input BUKAN 1 dan BUKAN 0
                # Komparasi C++: Operator 'and' di Python setara dengan '&&' di C++
                while lanjut_belanja != 1 and lanjut_belanja != 0:
                    print("[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai: ", end="", flush=True)
                    ok_guard, lanjut_baca, is_eof = baca_angka()
                    if not ok_guard:
                        if is_eof:
                            print("\n[Peringatan]: Input berakhir (EOF) pada validasi menu.")
                            sys.exit(1)
                        lanjut_belanja = -1
                    else:
                        lanjut_belanja = lanjut_baca
                print()
            else:
                print(f"[Info]: Batas maksimum buffer keranjang ({MAX_KERANJANG} item) telah tercapai!")
                lanjut_belanja = 0
                print()
        else:
            print("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n")

    print(f"[Info]: Pengisian keranjang belanja selesai. Total {jumlah_item_terpilih} jenis barang dipilih.")
    print()

    # ========================================================================
    # 6. KALKULASI SUBTOTAL, TOTAL KOTOR, & DISKON 5% (>= Rp 100.000)
    # ========================================================================
    BATAS_DISKON = 100000
    PERSEN_DISKON = 5

    total_belanja_kotor = 0
    for j in range(jumlah_item_terpilih):
        idx = keranjang_pilihan[j]
        subtotal_item[j] = harga_barang[idx] * keranjang_qty[j]
        total_belanja_kotor += subtotal_item[j]

    diskon_belanja = 0
    if total_belanja_kotor >= BATAS_DISKON:
        # Pakai floor division '//' agar tetap bilangan bulat persis seperti pembagian int '/' di C++
        diskon_belanja = (total_belanja_kotor * PERSEN_DISKON) // 100
    total_tagihan_akhir = total_belanja_kotor - diskon_belanja

    # ========================================================================
    # 7. INPUT PEMBAYARAN TUNAI & VALIDASI KURANG BAYAR VIA 'while' LOOP
    # ========================================================================
    print("======================================================================")
    print(f"Total Tagihan Kotor   : Rp {total_belanja_kotor}")
    print(f"Potongan Diskon (5%)  : Rp {diskon_belanja}")
    print(f"Total Tagihan Akhir   : Rp {total_tagihan_akhir}")
    print("======================================================================")

    uang_bayar = -1
    print("Masukkan Uang Tunai   : Rp ", end="", flush=True)
    ok_bayar, uang_baca, is_eof = baca_angka()
    while not ok_bayar:
        if is_eof:
            print("\n[Peringatan]: Input berakhir (EOF) saat memasukkan pembayaran.")
            sys.exit(1)
        print("[Peringatan]: Nominal uang tunai harus berupa angka! Masukkan ulang: Rp ", end="", flush=True)
        ok_bayar, uang_baca, is_eof = baca_angka()
    uang_bayar = uang_baca

    # Validasi Underpayment: ulangi selama uang tunai kurang dari tagihan akhir
    while uang_bayar < total_tagihan_akhir:
        uang_kurang = total_tagihan_akhir - uang_bayar
        print(f"[Peringatan]: Uang pembayaran kurang Rp {uang_kurang}! Total tagihan: Rp {total_tagihan_akhir}")
        print("Silakan masukkan nominal uang yang mencukupi: Rp ", end="", flush=True)
        ok_lunas, uang_baca, is_eof = baca_angka()
        if not ok_lunas:
            if is_eof:
                print("\n[Peringatan]: Input berakhir (EOF) saat pelunasan pembayaran.")
                sys.exit(1)
            uang_bayar = 0  # Reset ke 0 agar loop kurang bayar meminta nominal valid
            print("[Peringatan]: Nominal harus berupa angka bulat!")
        else:
            uang_bayar = uang_baca

    uang_kembalian = uang_bayar - total_tagihan_akhir
    print()

    # ========================================================================
    # 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
    # ========================================================================
    print("======================================================================")
    print("                     STRUK PEMBELIAN KONSUMEN")
    print("                       WARUNG MAKMUR JAYA")
    print(f"                    Kasir : {namaPengembang}")
    print("======================================================================")
    print(f"{'No':<4}{'Nama Produk':<24}{'Harga Satuan':<16}{'Qty':<6}Subtotal")
    print("----------------------------------------------------------------------")

    for j in range(jumlah_item_terpilih):
        idx = keranjang_pilihan[j]
        print(
            f"{j + 1:<4}"
            f"{katalog_barang[idx][1]:<24}"
            f"Rp {harga_barang[idx]:<13}"
            f"{keranjang_qty[j]:<6}"
            f"Rp {subtotal_item[j]}"
        )

    print("----------------------------------------------------------------------")
    print(f"{'Total Belanja Kotor':<28}: Rp {total_belanja_kotor}")
    print(f"{'Diskon Belanja (5%)':<28}: Rp {diskon_belanja}")
    print(f"{'Total Tagihan Akhir':<28}: Rp {total_tagihan_akhir}")
    print("----------------------------------------------------------------------")
    print(f"{'Uang Tunai Diserahkan':<28}: Rp {uang_bayar}")
    print(f"{'Uang Kembalian':<28}: Rp {uang_kembalian}")
    print("======================================================================")
    print()

    # ========================================================================
    # 9. FOOTER IDENTITAS TERMINAL (WAJIB ATURAN 12)
    # ========================================================================
    print("======================================================================")
    print(f"PROGRAM TRANSAKSI SELESAI ({versiProgram})")
    print("Data transaksi ini divalidasi dan dioperasikan oleh:")
    print(f"Pengembang : {namaPengembang}")
    print(f"Mahasiswa  : {namaMahasiswa} ({npmMahasiswa}) - Kelas {kelasMahasiswa}")
    print("======================================================================")


if __name__ == "__main__":
    main()


"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   [Inisialisasi Identitas & 4 Data Master] -> [Cetak Header Identitas]
   -> [Cetak Etalase via 'for']
   -> [Loop Keranjang: while lanjut_belanja == 1 and jumlah_item_terpilih < MAX_KERANJANG]
        |-> [Input Nomor Barang (1-4) + Guard Input Non-Numerik/EOF]
        |-> [Validasi Kuantitas: while qty_input <= 0]
        |-> [Simpan Item ke List Buffer Keranjang]
        |-> [Fast-Key 1/0 + Menu Guarding: while lanjut_belanja != 1 and lanjut_belanja != 0]
   -> [Akumulasi Total Kotor & Diskon 5% (>= Rp 100.000)]
   -> [Validasi Kurang Bayar: while uang_bayar < total_tagihan_akhir]
   -> [Cetak Struk Belanja via 'for'] -> [Cetak Footer Identitas] -> [Selesai]

2. CATATAN TEKNIS & PEMBEDA PYTHON VS C++ PADA VERSI 1d21:
   - Dynamic Typing vs Static Typing: Di C++, variabel harus dideklarasikan
     dengan tipe eksplisit ('int', 'string'). Di Python, tipe melekat pada
     objek nilai saat runtime, bukan pada nama variabel.
   - Pembagian Bulat ('//' vs '/'): Di C++, pembagian 'int / int' otomatis
     membuang pecahan. Di Python 3, operator '/' SELALU menghasilkan float
     (contoh: 106000 * 5 / 100 = 5300.0). Karena itu dipakai operator '//'
     (floor division) agar diskon tetap bertipe 'int' tanpa '.0'.
   - Format Kolom (f-string vs <iomanip>): C++ membutuhkan 'left << setw(24)'
     dan harus mereset 'right' agar state stream tidak bocor. Di Python,
     specifier '{nilai:<24}' bersifat lokal per field di dalam f-string,
     sehingga jauh lebih aman dari kebocoran format.
   - Struktur Blok Indentasi: Python menggunakan indentasi (4 spasi) untuk
     menandai blok 'while', 'if', dan 'def', menggantikan kurung kurawal '{ }'.

3. DEEP-DIVE PUSTAKA & PERINTAH YANG DIGUNAKAN (ATURAN 21):
   - Modul 'sys' (System-specific parameters and functions):
     * 'sys.stdin.readline()': Membaca satu baris penuh dari aliran input
       standar termasuk karakter '\\n'. Jika stream sudah berakhir (EOF), ia
       mengembalikan string kosong '' (berbeda dari baris kosong yang berisi
       '\\n'). Hal ini membuatnya ideal untuk mendeteksi EOF tanpa exception.
     * 'sys.exit(1)': Menghentikan eksekusi interpreter Python dan mengirim
       exit code 1 ke sistem operasi (padanan 'return 1;' di fungsi 'main()' C++).
   - Parameter 'end=""' dan 'flush=True' pada 'print()':
     Secara default 'print()' menambahkan '\\n' dan melakukan buffering
     ketika output diarahkan ke pipe. 'end=""' menjaga kursor tetap di baris
     yang sama, dan 'flush=True' memaksa teks prompt tampil seketika.
   - Blok 'if __name__ == "__main__":':
     Menjamin fungsi 'main()' hanya berjalan saat file dieksekusi langsung,
     bukan ketika diimpor sebagai modul oleh skrip uji atau modul lain.

4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Jebakan Logika De Morgan pada Menu Guarding: Menulis
     'while lanjut_belanja != 1 or lanjut_belanja != 0:' dengan operator 'or'.
     Kondisi tersebut SELALU bernilai True (karena 1 != 0 dan 0 != 1), yang
     berujung infinite loop! Operator yang benar adalah 'and'.
   - Lupa memakai '//' pada perhitungan diskon: Memakai '/' menghasilkan
     float '5300.0' sehingga tampilan struk dan parity angka meleset.
   - Menggunakan 'input()' tanpa menangani 'EOFError': Jika stream input
     terputus mendadak pada pengujian otomatis, 'input()' akan melempar
     traceback error alih-alih keluar rapi dengan pesan peringatan dan kode 1.
   - Tidak memvalidasi '.isascii()' sebelum 'int()': Pada Python 3, 'int()'
     menerima digit Unicode non-ASCII; pengecekan '.isascii()' memastikan
     hanya digit standar '0'-'9' yang diterima seperti perilaku 'cin' C++.
============================================================================
"""
