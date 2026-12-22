"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi Python
Bahasa       : Python 3.12 (Bahasa Scripting, Otomatisasi, & Rapid Prototyping)
Target UI    : CustomTkinter / PyQt / Flet (Desktop Modern GUI)
============================================================================

DESKRIPSI VERSI 1d20:
Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
   kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
2. Validasi kuantitas pembelian ('while qty_input <= 0:') agar kasir tidak
   lolos menginput angka nol atau negatif.
3. Validasi pembayaran tunai bertingkat ('while uang_bayar < total_tagihan_akhir:')
   untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.

PEDAGOGICAL DESIGN: MENGAPA BERALIH KE 'while' LOOP?
- 'for' loop cocok ketika jumlah putaran PASTI sejak awal (misal mencetak 4
  barang di etalase).
- 'while' loop wajib dipakai saat jumlah putaran TIDAK BISA DITEBAK di awal,
  seperti berapa kali pelanggan merogoh dompet untuk menambah uang yang kurang
  atau berapa jenis barang yang ingin dibeli sebelum menekan 'T'.

JEMBATAN PEMAHAMAN C++ KE PYTHON (ATURAN 13 - KOMPARASI SINTAKS):
1. Perintah Output (I/O):
   Fungsi 'print()' di Python adalah padanan langsung dari 'cout <<' di C++.
   Pemformatan kolom seperti 'setw(25)' dan 'left' pada '<iomanip>' C++
   digantikan oleh F-String Python '{teks:<25}' (lebih ringkas dan tidak
   meninggalkan state sticky di stream).
2. Perintah Input & Penanganan Error:
   Fungsi 'input()' di Python selalu mengembalikan teks ('str'), berbeda dengan
   'cin >>' di C++ yang membaca sesuai tipe variabel. Untuk mengubah teks ke
   angka bulat dipakai 'int()', sedangkan error huruf ditangkap dengan blok
   'try...except ValueError' dan akhir stream ditangkap lewat 'EOFError'.
3. Tipe Data & Struktur Program:
   Python bersifat dynamically typed (tidak perlu menulis 'int' atau 'string'
   saat deklarasi variabel) dan memakai List dinamis pengganti static array C++.
   Sama seperti C++, di Versi 1d20 ini kode ditulis secara PROSEDURAL murni
   di dalam fungsi 'main()' (BELUM membungkus data menjadi objek/Class OOP).

NAMING CONVENTIONS (PEP 8 STYLE GUIDE) & KOMPROMI ATURAN 12:
- Berdasarkan panduan resmi Python Enhancement Proposal (PEP 8):
  1. Variabel lokal dan fungsi memakai 'snake_case' (huruf kecil dipisah
     underscore, contoh: 'katalog_barang', 'total_belanja_kotor', 'uang_bayar').
  2. Konstanta program memakai 'UPPER_SNAKE_CASE' ('JUMLAH_BARANG',
     'MAX_KERANJANG').
- Catatan Kompromi Template Aturan 12 vs PEP 8:
  Lima variabel identitas template ('namaPengembang', 'namaMahasiswa',
  'npmMahasiswa', 'kelasMahasiswa', 'versiProgram') dipertahankan memakai
  gaya 'camelCase' persis sesuai kontrak template Aturan 12 lintas bahasa
  agar mudah dikenali mahasiswa saat mengisi watermark identitas.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
- Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
  BRG01, BRG14) dalam urutan non-sekuensial.
- Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
  melengkapinya secara mandiri pada tugas praktikum.
- Paradigma masih prosedural murni di dalam 'main()' tanpa Class OOP.
============================================================================
"""

import sys  # Baru di 1d20: akses sys.exit(1) untuk henti paksa dengan exit code error saat EOF fatal


def main():
    # ========================================================================
    # 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    # ========================================================================
    # Template identitas Aturan 12: isi variabel ini dengan biodata masing-masing.
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa = "Budi Santoso"
    npmMahasiswa = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram = "Versi 1d20"

    # ========================================================================
    # 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    # ========================================================================
    # Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
    # BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
    JUMLAH_BARANG = 4

    # Matriks List 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
    katalog_barang = [
        ["BRG03", "Minyak Goreng Sawit", "Sembako"],
        ["BRG08", "Susu Kental Manis", "Minuman"],
        ["BRG01", "Beras Ramos", "Sembako"],
        ["BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"],
    ]

    # List 1D paralel untuk harga satuan barang (dalam Rupiah)
    harga_barang = [
        35000,  # Harga BRG03 - Minyak Goreng Sawit
        12500,  # Harga BRG08 - Susu Kental Manis
        75000,  # Harga BRG01 - Beras Ramos
        19500,  # Harga BRG14 - Deterjen Bubuk Bersih
    ]

    # ========================================================================
    # 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
    # ========================================================================
    # Padanan 'cout << ... << endl;' di C++ adalah 'print(...)' di Python.
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR {versiProgram}")
    print("Praktikum Pemrograman Berorientasi Objek 2026/2027")
    print("----------------------------------------------------------------------")
    print(f"Pengembang : {namaPengembang}")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"NPM        : {npmMahasiswa}")
    print(f"Nama       : {namaMahasiswa}")
    print("======================================================================")
    print()

    # ========================================================================
    # 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    # ========================================================================
    # 'for' tetap ideal di sini karena jumlah master etalase sudah pasti = 4.
    print("DAFTAR PRODUK PILIHAN DI ETALASE:")
    print("----------------------------------------------------------------------")
    # F-String '{teks:<4}' rata kiri lebar 4 karakter (padanan setw(4) + left di C++)
    print(f"{'No':<4}{'Kode':<8}{'Nama Produk':<25}{'Kategori':<15}Harga Satuan")
    print("----------------------------------------------------------------------")

    for i in range(JUMLAH_BARANG):
        print(
            f"{i + 1:<4}"
            f"{katalog_barang[i][0]:<8}"
            f"{katalog_barang[i][1]:<25}"
            f"{katalog_barang[i][2]:<15}"
            f"Rp {harga_barang[i]}"
        )
    print("----------------------------------------------------------------------")
    print(f"[Info]: {JUMLAH_BARANG} Produk berhasil dimuat ke etalase secara otomatis.")
    print()

    # ========================================================================
    # 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
    # ========================================================================
    # Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
    # kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
    MAX_KERANJANG = 10
    keranjang_pilihan = []  # Menyimpan indeks barang (0..JUMLAH_BARANG-1)
    keranjang_qty = []      # Menyimpan kuantitas beli per item
    subtotal_item = []      # Menyimpan subtotal harga per item

    jumlah_item_terpilih = 0
    tambah_lagi = "Y"

    print("--- INPUT TRANSAKSI KERANJANG BELANJA ---")
    # Kondisi awal diuji sebelum putaran: lanjut selama user pilih Y/y dan troli belum penuh
    while tambah_lagi in ("Y", "y") and jumlah_item_terpilih < MAX_KERANJANG:
        # Pengaman input: tangkap EOFError jika stream habis & ValueError jika bukan angka
        try:
            raw_pilihan = input(f"Pilih Nomor Barang di Etalase (1-{JUMLAH_BARANG}) : ")
        except EOFError:
            print("\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.")
            break

        try:
            nomor_pilihan = int(raw_pilihan.strip())
        except ValueError:
            print("[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.")
            continue  # Lompat ke awal loop while tanpa menambah item ke keranjang

        # Cek apakah nomor barang berada pada rentang etalase yang sah
        if 1 <= nomor_pilihan <= JUMLAH_BARANG:
            idx = nomor_pilihan - 1  # Konversi 1-based user input ke 0-based index list

            # Validasi Kuantitas Positif via 'while' (Sanity Check)
            # Selama qty_input <= 0, kasir dikunci untuk input ulang sampai valid
            qty_input = 0
            while qty_input <= 0:
                try:
                    raw_qty = input(f"Jumlah Beli {katalog_barang[idx][1]} : ")
                except EOFError:
                    print("\n[Info]: Input berakhir (EOF). Transaksi dihentikan.")
                    sys.exit(1)  # Keluar dengan kode 1 (setara 'return 1;' di C++)

                try:
                    qty_input = int(raw_qty.strip())
                except ValueError:
                    qty_input = 0
                    print("[Peringatan]: Kuantitas harus berupa angka bulat positif!")
                    continue

                if qty_input <= 0:
                    print("[Peringatan]: Kuantitas harus minimal 1!")

            # Simpan transaksi item yang valid ke dalam list keranjang
            keranjang_pilihan.append(idx)
            keranjang_qty.append(qty_input)
            jumlah_item_terpilih += 1

            # Tanya konfirmasi tambah barang jika kapasitas maksimal belum tercapai
            if jumlah_item_terpilih < MAX_KERANJANG:
                print("Tambah barang belanjaan lagi? (Y/T) : ", end="", flush=True)
                while True:
                    try:
                        raw_tambah = input()
                    except EOFError:
                        print("\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.")
                        tambah_lagi = "T"
                        break
                    teks_tambah = raw_tambah.strip()
                    if teks_tambah:
                        tambah_lagi = teks_tambah[0]
                        break
                print()
            else:
                print(
                    f"[Info]: Keranjang belanja telah mencapai batas maksimum ({MAX_KERANJANG} item)!"
                )
                tambah_lagi = "T"
        else:
            print("[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.")

    # Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
    if jumlah_item_terpilih == 0:
        print("[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.")
        print("======================================================================")
        print(f"PROGRAM TRANSAKSI SELESAI ({versiProgram})")
        print(f"Pengembang     : {namaPengembang}")
        print(f"Kasir Bertugas : {namaMahasiswa} ({npmMahasiswa}) - Kelas: {kelasMahasiswa}")
        print("======================================================================")
        return

    print(
        f"[Info]: Pengisian keranjang belanja selesai. Total {jumlah_item_terpilih} jenis barang dipilih."
    )
    print()

    # ========================================================================
    # 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
    # ========================================================================
    total_belanja_kotor = 0  # Accumulator variable untuk menjumlahkan seluruh subtotal
    for j in range(jumlah_item_terpilih):
        idx = keranjang_pilihan[j]
        subtotal = harga_barang[idx] * keranjang_qty[j]
        subtotal_item.append(subtotal)
        total_belanja_kotor += subtotal

    # Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
    diskon_belanja = 0
    if total_belanja_kotor >= 100000:
        diskon_belanja = int(total_belanja_kotor * 0.05 + 0.5)  # Pembulatan aman ke integer
    total_tagihan_akhir = total_belanja_kotor - diskon_belanja

    # ========================================================================
    # 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
    # ========================================================================
    print("======================================================================")
    print(f"Total Tagihan Kotor   : Rp {total_belanja_kotor}")
    print(f"Potongan Diskon (5%)  : Rp {diskon_belanja}")
    print(f"Total Tagihan Akhir   : Rp {total_tagihan_akhir}")
    print("======================================================================")

    uang_bayar = 0
    input_bayar_valid = False
    while not input_bayar_valid:
        try:
            raw_bayar = input("Masukkan Uang Tunai   : Rp ")
        except EOFError:
            print("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.")
            sys.exit(1)

        try:
            uang_bayar = int(raw_bayar.strip())
            input_bayar_valid = True
        except ValueError:
            print("[Peringatan]: Nominal uang tunai harus berupa angka!")

    # Selama uang tunai masih kurang dari total tagihan, tolak penyelesaian & tagih ulang
    while uang_bayar < total_tagihan_akhir:
        kekurangan = total_tagihan_akhir - uang_bayar
        print(
            f"[Peringatan]: Uang pembayaran kurang Rp {kekurangan}! "
            f"Total tagihan: Rp {total_tagihan_akhir}."
        )
        try:
            raw_ulang = input("Silakan masukkan nominal uang yang mencukupi: Rp ")
        except EOFError:
            print("\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.")
            sys.exit(1)

        try:
            uang_bayar = int(raw_ulang.strip())
        except ValueError:
            uang_bayar = 0
            print("[Peringatan]: Nominal uang tunai harus berupa angka!")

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
    print(f"{'No':<4}{'Nama Produk':<25}{'Harga Satuan':<15}{'Qty':<6}Subtotal")
    print("----------------------------------------------------------------------")

    for j in range(jumlah_item_terpilih):
        idx = keranjang_pilihan[j]
        print(
            f"{j + 1:<4}"
            f"{katalog_barang[idx][1]:<25}"
            f"Rp {harga_barang[idx]:<12}"
            f"{keranjang_qty[j]:<6}"
            f"Rp {subtotal_item[j]}"
        )

    print("----------------------------------------------------------------------")
    print(f"{'Total Belanja Kotor':<29}: Rp {total_belanja_kotor}")
    print(f"{'Diskon Belanja (5%)':<29}: Rp {diskon_belanja}")
    print(f"{'Total Tagihan Akhir':<29}: Rp {total_tagihan_akhir}")
    print("----------------------------------------------------------------------")
    print(f"{'Uang Tunai Diserahkan':<29}: Rp {uang_bayar}")
    print(f"{'Uang Kembalian':<29}: Rp {uang_kembalian}")
    print("======================================================================")
    print()

    # ========================================================================
    # 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
    # ========================================================================
    print("======================================================================")
    print(f"PROGRAM TRANSAKSI SELESAI ({versiProgram})")
    print("Terima kasih telah berbelanja di Warung Makmur Jaya!")
    print(f"Pengembang     : {namaPengembang}")
    print(f"Kasir Bertugas : {namaMahasiswa} ({npmMahasiswa}) - Kelas: {kelasMahasiswa}")
    print("======================================================================")


# Entry point standar Python: jalankan main() hanya saat file dieksekusi langsung
if __name__ == "__main__":
    main()


"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
   [Inisialisasi Identitas & 4 Master Produk]
     -> [Cetak Header & Etalase via 'for']
     -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
          |-- [Validasi Nomor Barang 1..4]
          '-- [Loop Validasi Kuantitas 'while qty_input <= 0:']
     -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
     -> [Loop Validasi Pembayaran 'while uang_bayar < total_tagihan_akhir:']
     -> [Cetak Struk Belanja via 'for' (sebanyak jumlah_item_terpilih)]
     -> [Cetak Footer Identitas & Selesai]

2. DEEP-DIVE PUSTAKA & FITUR BARU VERSI 1d20 (ATURAN 21):
   - 'import sys' dan 'sys.exit(1)':
     Modul 'sys' (System-specific parameters and functions) adalah pustaka
     bawaan interpreter Python. Fungsi 'sys.exit(1)' melempar pengecualian
     'SystemExit(1)' untuk menghentikan proses secara rapi sambil memberi
     sinyal ke sistem operasi (exit code 1) bahwa transaksi terputus secara
     abnormal (EOF fatal), sama persis seperti 'return 1;' di fungsi 'main()'
     pada C++.
   - Blok 'try ... except ValueError' vs 'cin.clear()' di C++:
     Di C++, jika user mengetik huruf saat program mengharapkan angka, objek
     'cin' masuk ke status gagal ('failbit') dan huruf tetap mengendap di
     buffer sehingga butuh 'cin.clear()' dan 'cin.ignore()'. Di Python, fungsi
     'input()' selalu membaca satu baris penuh sampai tombol Enter ('\n'),
     lalu 'int(...)' melempar 'ValueError' jika teks bukan bilangan bulat.
     Karena baris sudah habis terbaca, tidak ada sisa buffer yang menyangkut!
   - Penanganan 'EOFError' pada 'input()':
     Ketika program diuji lewat pipeline otomatis (redirect stdin) atau user
     menekan Ctrl+Z (Windows) / Ctrl+D (Linux/macOS), fungsi 'input()' akan
     memicu 'EOFError' (End-Of-File). Menangkapnya mencegah traceback crash
     dan menjaga program berhenti dengan pesan yang informatif.
   - Perbedaan Terminologi Prosedural vs PBO (Aturan 13):
     Di Versi 1d20 ini, seluruh data masih berupa variabel dan List yang
     berdiri sendiri di dalam fungsi prosedural 'main()'. Saat masuk ke
     Versi 3a (PBO murni), variabel tersebut akan berevolusi menjadi Atribut
     dan fungsi independen menjadi Method di dalam sebuah Class.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa mengonversi hasil 'input()' dengan 'int()':
     Operasi seperti 'qty_input <= 0' akan memicu 'TypeError' karena Python
     tidak mengizinkan perbandingan '<=' antara tipe 'str' dan 'int'.
   - Salah indentasi (IndentationError) di dalam blok 'while':
     Python tidak memakai kurung kurawal '{}' seperti C++. Jika baris
     konfirmasi 'tambah_lagi' tidak sejajar di dalam blok 'if', alur loop
     akan berubah total atau gagal dijalankan.
   - Lupa inisialisasi 'qty_input = 0' sebelum 'while qty_input <= 0:':
     Python akan memicu 'UnboundLocalError' saat kondisi 'while' dievaluasi.
   - Menulis '=' (assignment) alih-alih '==' atau 'in' di kondisi 'while':
     Hal ini langsung memicu 'SyntaxError' di Python.
============================================================================
"""
