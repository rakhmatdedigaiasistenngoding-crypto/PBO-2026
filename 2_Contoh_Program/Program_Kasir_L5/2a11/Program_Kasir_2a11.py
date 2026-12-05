"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi Python
Bahasa       : Python 3.12 (Dynamic Typing & Interpreted)
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop Cepat & Otomatisasi)
============================================================================

DESKRIPSI VERSI 2a11:
Melanjutkan Versi 2a10 (prosedur dekoratif tanpa parameter), pada Versi 2a11
kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
1. Prosedur Dinamis 'cetak_garis_pemisah(karakter, panjang)':
   Tidak lagi kaku 65 karakter; pemanggil bebas menentukan simbol serta
   panjang garis sesuai kebutuhan lebar tabel (fleksibel & reusable).
2. Prosedur Berparameter Data 'tampilkan_etalase(kode, nama, kategori, harga)':
   Blok perulangan pencetakan daftar produk dipindahkan keluar dari 'main()'
   ke prosedur terisolasi yang menerima list paralel.
3. Prosedur Header & Footer Berparameter Identitas:
   'tampilkan_header_program(...)' dan 'tampilkan_footer_program(...)' menerima
   argumen identitas pengembang, versi, serta watermark biodata mahasiswa.
4. Arsitektur Multi-Session POS & Clean Main:
   Fungsi 'main()' kini lebih ramping karena logika tampilan etalase sudah
   didelegasikan ke prosedur berparameter. Pencetakan nota struk sengaja
   masih diletakkan di 'main()' sebagai baseline pembanding bagi mahasiswa.

JEMBATAN PEMAHAMAN C++ KE PYTHON (KOMPARASI SINTAKS - ATURAN 13):
- Output Terminal : 'print()' di Python adalah padanan dari 'cout <<' di C++.
  Secara bawaan 'print()' langsung menambah baris baru ('endl' di C++).
- Tipe Data       : C++ bersifat statically typed ('const string&', 'int'),
  sedangkan Python bersifat dynamically typed (tipe nilai menempel pada objek
  saat runtime, tanpa perlu deklarasi tipe di depan variabel).
- Array Passing   : Di C++, array mengalami 'array-to-pointer decay' sehingga
  wajib mengirim 'int jumlahMaster' terpisah. Di Python, struktur 'list'
  adalah objek cerdas yang menyimpan panjangnya sendiri via fungsi 'len()'.
- Struktur File   : Seperti C++ (dan berbeda dengan Java/C#), Python tidak
  memaksa kode dibungkus dalam 'class' di level awal prosedural ini.

EDUKASI STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - PEP 8):
Mengacu pada standar resmi Python Enhancement Proposal 8 (PEP 8):
1. Fungsi / Prosedur : 'snake_case' diawali kata kerja (verb),
                       contoh: cetak_garis_pemisah(), tampilkan_etalase().
2. Variabel Lokal    : 'snake_case' deskriptif, contoh: total_tagihan_akhir.
3. Konstanta         : 'UPPER_SNAKE_CASE', contoh: JUMLAH_MASTER, MAX_KERANJANG.

CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
Berdasarkan PEP 8, variabel dan konstanta lazimnya memakai 'snake_case' atau
'UPPER_SNAKE_CASE'. Namun, 5 variabel identitas template Aturan 12
(namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram)
sengaja dipertahankan dalam 'camelCase' sebagai kompromi lintas bahasa agar
seragam di seluruh 9 bahasa pemrograman dan mudah dikenali mahasiswa.

METODE EVALUASI (THE MISSING CODE METHOD):
Contoh program dosen ini murni berupa baseline kasir netral:
- Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
  BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
  BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
- Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
  dan dilengkapi sendiri oleh mahasiswa.

TUGAS MAHASISWA (RINGKASAN):
1. Perluas master etalase menjadi tepat 10 barang acak dari 20 produk master.
2. Lengkapi 2 atribut yang hilang (stok bertipe int & satuan bertipe string
   dengan akhiran '_NPM').
3. Perbarui prosedur tampilan etalase menjadi 7 kolom, pindahkan pencetakan
   struk ke prosedur berparameter mandiri, serta lengkapi prosedur audit stok
   kritis dan reset keranjang sesuai modul soal Versi 2a11.
4. Terapkan skema diskon NPM (5% ganjil / 10% genap jika total >= Rp 100.000).
5. Isi variabel identitas template pada Header & Footer terminal.
============================================================================
"""

import sys  # Aturan 21: Pustaka sistem untuk akses aliran input 'sys.stdin' dan 'sys.exit(1)'


# ============================================================================
# DEKLARASI PROSEDUR BERPARAMETER DOSEN (SUBPROGRAM DEF TANPA RETURN)
# ============================================================================

def cetak_garis_pemisah(karakter="=", panjang=65):
    """
    Prosedur 1: cetak_garis_pemisah
    Mencetak garis pembatas dengan simbol dan panjang yang bisa dikustomisasi.
    Parameter default ('=' dan 65) bekerja mirip default argument di C++.
    """
    # Di Python, perkalian string (karakter * panjang) langsung menggantikan loop 'for' C++!
    print(karakter * panjang)


def tampilkan_header_program(
    nama_pengembang,
    nama_mahasiswa,
    npm_mahasiswa,
    kelas_mahasiswa,
    versi_program,
):
    """
    Prosedur 2: tampilkan_header_program
    Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
    Komparasi C++: Python mengirim referensi objek string secara otomatis tanpa
    perlu sintaks pointer/referensi seperti 'const string&' di C++.
    """
    cetak_garis_pemisah("=", 75)
    print(f"             SISTEM KASIR WARUNG MAKMUR JAYA ({versi_program})")
    print("     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)")
    cetak_garis_pemisah("=", 75)
    # Watermark Identitas Template (Aturan 12)
    print(f"Pengembang : {nama_pengembang}")
    print(f"Versi      : {versi_program}")
    print(f"Kelas      : {kelas_mahasiswa}")
    print(f"NPM        : {npm_mahasiswa}")
    print(f"Mahasiswa  : {nama_mahasiswa}")
    print("Status     : Baseline Master V2a11 (Prosedural Menuju PBO)")
    cetak_garis_pemisah("-", 75)
    print()


def tampilkan_etalase(kode, nama, kategori, harga):
    """
    Prosedur 3: tampilkan_etalase
    Mencetak daftar inventaris produk 5 kolom dengan menerima list paralel.
    Komparasi C++: Tidak perlu parameter 'jumlah_master' terpisah karena list
    Python mengetahui panjangnya sendiri lewat fungsi bawaan 'len(kode)'.
    """
    print("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    # Aturan 21: f-string format specifier (:<N rata kiri, :>N rata kanan) menggantikan setw(N) di C++ <iomanip>
    print(
        f"{'No':<4}{'Kode':<10}{'Nama Barang':<26}{'Kategori':<16}{'Harga Satuan':>15}"
    )
    cetak_garis_pemisah("-", 75)

    jumlah_master = len(kode)  # Aturan 21: len() menghitung jumlah elemen dalam list secara O(1)
    for i in range(jumlah_master):  # Aturan 21: range(n) menghasilkan deret 0..n-1 seperti for(int i=0; i<n; i++)
        print(
            f"{i + 1:<4}{kode[i]:<10}{nama[i]:<26}{kategori[i]:<16}"
            f"{'Rp ':>8}{harga[i]:<7}"
        )

    cetak_garis_pemisah("-", 75)


def tampilkan_footer_program(
    nama_pengembang,
    nama_mahasiswa,
    npm_mahasiswa,
    kelas_mahasiswa,
    versi_program,
):
    """
    Prosedur 4: tampilkan_footer_program
    Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
    """
    print()
    cetak_garis_pemisah("=", 75)
    print("                  TERIMA KASIH ATAS KUNJUNGAN ANDA")
    print("             Barang yang sudah dibeli tidak dapat ditukar")
    print("            kecuali ada perjanjian retur maksimal 1x24 jam")
    print("                dengan menyertakan struk transaksi sah.")
    cetak_garis_pemisah("=", 75)
    print(f"Pengembang   : {nama_pengembang} ({versi_program})")
    print(f"Mahasiswa    : {nama_mahasiswa} (NPM: {npm_mahasiswa})")
    print(f"Kelas        : {kelas_mahasiswa}")
    print("Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan")
    cetak_garis_pemisah("=", 75)


def baca_angka():
    """
    Fungsi Utilitas Input: baca_angka
    Membaca angka bulat yang valid dari stdin secara aman.
    Mengembalikan int jika valid, atau None jika aliran input mencapai EOF.
    Komparasi C++: Menggantikan 'cin >> target' + 'cin.clear()' + 'cin.ignore()'.
    """
    while True:
        baris = sys.stdin.readline()  # Aturan 21: Membaca satu baris utuh dari stdin; mengembalikan "" saat EOF
        if baris == "":
            return None

        teks = baris.strip()
        if teks == "":
            continue

        # Validasi ketat agar hanya menerima angka bulat ASCII bertanda opsional (+ / -)
        bagian_digit = teks[1:] if teks[0] in ("+", "-") else teks
        if bagian_digit.isascii() and bagian_digit.isdigit():
            return int(teks)

        # end="" & flush=True menjaga kursor tetap di baris yang sama seperti 'cout << ...' tanpa endl
        print(
            "[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ",
            end="",
            flush=True,
        )


# ============================================================================
# FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
# ============================================================================

def main():
    # ====================================================================
    # 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
    # ====================================================================
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa = "Budi Santoso"
    npmMahasiswa = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram = "Versi 2a11"

    # Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
    # 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
    # 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
    # 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
    # 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
    # *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
    JUMLAH_MASTER = 4

    kode_barang = ["BRG08", "BRG01", "BRG18", "BRG15"]
    nama_barang = [
        "Susu Kental Manis",
        "Beras Ramos 5kg",
        "Garam Dapur Beryodium",
        "Pewangi Pakaian Segar",
    ]
    kategori_barang = ["Minuman", "Sembako", "Bumbu Dapur", "Perlengkapan"]
    harga_barang = [12500, 75000, 4000, 16000]

    # Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
    nama_kasir = namaPengembang
    waktu_transaksi = "2026-11-09 10:30:00"

    # Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
    total_pelanggan_shift = 0
    total_omset_shift = 0

    # Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
    tampilkan_header_program(
        namaPengembang,
        namaMahasiswa,
        npmMahasiswa,
        kelasMahasiswa,
        versiProgram,
    )

    # ====================================================================
    # 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (EMULASI DO-WHILE VIA WHILE TRUE)
    # ====================================================================
    # Komparasi C++: Python tidak memiliki sintaks 'do { ... } while (...);'.
    # Sebagai gantinya, kita memakai 'while True:' dengan kondisi 'break' di akhir blok.
    while True:
        # Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
        MAX_KERANJANG = 10
        keranjang_index_barang = []
        keranjang_qty = []
        keranjang_subtotal = []
        jumlah_item_keranjang = 0

        print(f">>> MEMULAI TRANSAKSI PELANGGAN KE-{total_pelanggan_shift + 1} <<<")
        print(f"Waktu Sistem : {waktu_transaksi}")
        cetak_garis_pemisah("-", 75)

        # Panggil Prosedur Berparameter: kirim 4 list paralel ke tampilkan_etalase()
        tampilkan_etalase(kode_barang, nama_barang, kategori_barang, harga_barang)

        # Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
        lanjut_belanja = 1
        while lanjut_belanja == 1:
            if jumlah_item_keranjang >= MAX_KERANJANG:
                print(
                    f"[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal {MAX_KERANJANG} item)!"
                )
                break

            print(f"\nPilih Nomor Barang (1 - {JUMLAH_MASTER}) : ", end="", flush=True)
            nomor_pilihan = baca_angka()
            if nomor_pilihan is None:
                sys.exit(1)

            # Menu Guarding: tolak pilihan di luar 1..JUMLAH_MASTER
            while nomor_pilihan < 1 or nomor_pilihan > JUMLAH_MASTER:
                print(
                    f"[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai {JUMLAH_MASTER} : ",
                    end="",
                    flush=True,
                )
                nomor_pilihan = baca_angka()
                if nomor_pilihan is None:
                    sys.exit(1)

            index_dipilih = nomor_pilihan - 1
            print("Masukkan Jumlah Kuantitas Beli : ", end="", flush=True)
            qty_beli = baca_angka()
            if qty_beli is None:
                sys.exit(1)

            # Validasi Kuantitas Positif (>= 1)
            while qty_beli <= 0:
                print(
                    "[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ",
                    end="",
                    flush=True,
                )
                qty_beli = baca_angka()
                if qty_beli is None:
                    sys.exit(1)

            # Simpan entri ke list keranjang menggunakan .append()
            subtotal_item = harga_barang[index_dipilih] * qty_beli
            keranjang_index_barang.append(index_dipilih)
            keranjang_qty.append(qty_beli)
            keranjang_subtotal.append(subtotal_item)
            jumlah_item_keranjang += 1

            print(
                f"-> Berhasil ditambahkan: {nama_barang[index_dipilih]} "
                f"({qty_beli} unit) = Rp {subtotal_item}"
            )

            # Konfirmasi tambah item lagi
            print(
                "Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ",
                end="",
                flush=True,
            )
            lanjut_belanja = baca_angka()
            if lanjut_belanja is None:
                sys.exit(1)

            while lanjut_belanja != 1 and lanjut_belanja != 0:
                print(
                    "[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ",
                    end="",
                    flush=True,
                )
                lanjut_belanja = baca_angka()
                if lanjut_belanja is None:
                    sys.exit(1)

        # Kalkulasi Total Belanja & Ringkasan Pembayaran
        total_belanja_kotor = 0
        for i in range(jumlah_item_keranjang):
            total_belanja_kotor += keranjang_subtotal[i]

        # Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
        diskon_belanja = 0
        total_tagihan_akhir = total_belanja_kotor - diskon_belanja

        print()
        cetak_garis_pemisah("=", 75)
        print("RINGKASAN PEMBAYARAN KONSUMEN")
        cetak_garis_pemisah("-", 75)
        print(f"{'Total Belanja Kotor':<28}: Rp {total_belanja_kotor}")
        print(f"{'Diskon Belanja':<28}: Rp {diskon_belanja}")
        print(f"{'Total Tagihan Akhir':<28}: Rp {total_tagihan_akhir}")
        cetak_garis_pemisah("-", 75)

        # Pembayaran Tunai & Validasi Underpayment
        print("Masukkan Uang Pembayaran Tunai : Rp ", end="", flush=True)
        uang_bayar = baca_angka()
        if uang_bayar is None:
            sys.exit(1)

        while uang_bayar < total_tagihan_akhir:
            selisih_kurang = total_tagihan_akhir - uang_bayar
            print(
                f"[Peringatan]: Uang pembayaran kurang sebesar Rp {selisih_kurang}!"
            )
            print(
                "Masukkan kembali uang tunai yang mencukupi : Rp ",
                end="",
                flush=True,
            )
            uang_bayar = baca_angka()
            if uang_bayar is None:
                sys.exit(1)

        uang_kembalian = uang_bayar - total_tagihan_akhir
        print(f"Uang Kembalian Konsumen          : Rp {uang_kembalian}\n")

        # Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
        cetak_garis_pemisah("=", 75)
        print("                           WARUNG MAKMUR JAYA")
        print("                      NOTA RESMI PENJUALAN RITEL")
        print(f"Waktu Transaksi : {waktu_transaksi}")
        print(f"Kasir Bertugas  : {nama_kasir}")
        cetak_garis_pemisah("-", 75)
        print(
            f"{'No':<4}{'Nama Barang':<26}{'Qty':<8}{'Harga':>14}{'Subtotal':>18}"
        )
        cetak_garis_pemisah("-", 75)

        for i in range(jumlah_item_keranjang):
            idx = keranjang_index_barang[i]
            print(
                f"{i + 1:<4}{nama_barang[idx]:<26}{keranjang_qty[i]:<8}"
                f"{'Rp ':>7}{harga_barang[idx]:<7}{'Rp ':>7}{keranjang_subtotal[i]:<11}"
            )

        cetak_garis_pemisah("-", 75)
        print(f"{'Total Tagihan Akhir':<38}: Rp {total_tagihan_akhir}")
        print(f"{'Uang Pembayaran Tunai':<38}: Rp {uang_bayar}")
        print(f"{'Uang Kembalian':<38}: Rp {uang_kembalian}")
        cetak_garis_pemisah("=", 75)
        print()

        # Akumulasi Statistik Shift Kasir
        total_pelanggan_shift += 1
        total_omset_shift += total_tagihan_akhir

        # Konfirmasi Pelanggan Berikutnya
        print(
            "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
            end="",
            flush=True,
        )
        lanjut_sesi = baca_angka()
        if lanjut_sesi is None:
            sys.exit(1)

        while lanjut_sesi != 1 and lanjut_sesi != 0:
            print(
                "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ",
                end="",
                flush=True,
            )
            lanjut_sesi = baca_angka()
            if lanjut_sesi is None:
                sys.exit(1)

        print()
        if lanjut_sesi != 1:
            break

    # ====================================================================
    # 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
    # ====================================================================
    cetak_garis_pemisah("=", 75)
    print("                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR")
    print("                            WARUNG MAKMUR JAYA")
    print(f"                       Penanggung Jawab : {nama_kasir}")
    print(f"                       Waktu Penutupan  : {waktu_transaksi}")
    cetak_garis_pemisah("=", 75)
    print(f"{'Jumlah Pelanggan Dilayani':<28}: {total_pelanggan_shift} Transaksi")
    print(f"{'Total Omset Penjualan':<28}: Rp {total_omset_shift}")
    print(f"{'Status Operasional Kasir':<28}: SHIFT SELESAI (KASIR RESMI DITUTUP)")
    cetak_garis_pemisah("=", 75)

    # Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
    tampilkan_footer_program(
        namaPengembang,
        namaMahasiswa,
        npmMahasiswa,
        kelasMahasiswa,
        versiProgram,
    )


if __name__ == "__main__":
    main()

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
   [Mulai]
     -> [Inisialisasi Identitas Aturan 12 & 4 List Master Paralel]
     -> [Panggil tampilkan_header_program(...)]
     -> [while True { Reset List Keranjang -> Panggil tampilkan_etalase(...)
                      -> Loop Input Item & Menu Guarding -> Kalkulasi Total
                      -> Validasi Pembayaran Tunai -> Cetak Nota Struk
                      -> Akumulasi Shift -> Cek lanjut_sesi != 1 -> break }]
     -> [Cetak Laporan Rekapitulasi Shift Harian]
     -> [Panggil tampilkan_footer_program(...)]
   [Selesai]

2. DEEP-DIVE PUSTAKA & MEKANISME MEMORI PYTHON (ATURAN 21):
   - Modul 'sys'        : Menyediakan akses ke stream sistem operasi seperti
                          'sys.stdin.readline()' dan terminasi proses dengan
                          kode keluar eksplisit via 'sys.exit(1)' saat EOF.
   - f-string Formatting: Fitur modern Python (3.6+) untuk menyisipkan nilai
                          ekspresi sekaligus mengatur lebar kolom (':<26' untuk
                          rata kiri 26 karakter, ':>15' untuk rata kanan).
                          Berbeda dengan 'setw()' + 'left'/'right' di C++ yang
                          state-nya bisa bocor ke baris berikutnya, format pada
                          f-string bersifat lokal per ekspresi sehingga aman!
   - List Passing       : List di Python dilewatkan sebagai object reference.
                          Prosedur 'tampilkan_etalase()' langsung membaca
                          panjang data memakai 'len(kode)' tanpa butuh parameter
                          tambahan 'jumlah_master' seperti array decay di C++.
   - Dynamic Typing     : Python tidak memaksa deklarasi tipe seperti 'int' atau
                          'string' di depan variabel; tipe melekat pada objeknya.

3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
   - Saat ini 4 atribut produk masih terpisah menjadi 4 list paralel
     (kode_barang, nama_barang, kategori_barang, harga_barang) dan prosedur
     'tampilkan_etalase()' harus menerima keempat list tersebut.
   - Pada paradigma OOP nanti (Seri 3a), data dan fungsi independen tersebut
     akan digabung menjadi Atribut dan Method di dalam cetakan objek.

4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Salah indentasi (spasi vs tab): Python menentukan blok kode ('def', 'while',
     'if') dari kedalaman spasi (wajib konsisten 4 spasi), bukan kurung kurawal.
   - Memanggil 'input()' saat aliran stdin terputus EOF tanpa menangani
     'EOFError': menggunakan 'sys.stdin.readline()' memudahkan deteksi EOF
     secara bersih agar program berhenti dengan 'sys.exit(1)'.
   - Lupa mengosongkan list keranjang di setiap awal iterasi sesi pelanggan
     baru, menyebabkan barang pelanggan sebelumnya ikut terbawa.
   - Menggunakan '==' alih-alih 'is None' saat mengecek nilai kosong 'None'.
============================================================================
"""
