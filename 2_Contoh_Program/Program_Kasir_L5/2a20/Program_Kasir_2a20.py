"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : Versi 2a20 (Modularisasi Fungsi Berpenilai Kembali & Waktu Sistem) - Edisi Python
Bahasa       : Python 3.12 (Prosedural Modular)
Target UI    : CustomTkinter / PyQt / Flet (Ekosistem Aplikasi Desktop & Otomatisasi)
============================================================================

DESKRIPSI VERSI 2a20:
Pada versi ini, sistem kasir Warung Makmur Jaya melanjutkan Seri 2 (Modularisasi Kode)
dengan memisahkan prosedur (aksi cetak layar) dan FUNGSI BERPENILAI KEMBALI
(Function with Return Value) serta pembangkit jejak waktu sistem secara mandiri:
1. Pemisahan Prosedur (tanpa return / mengembalikan None) vs Fungsi Berpenilai Kembali:
   - Prosedur dipakai untuk aksi tampilan/efek samping ke terminal seperti:
     tampilkanHeaderProgram(), cetakGarisPemisah(), tampilkanEtalase(),
     cetakLaporanRekapitulasi(), dan tampilkanFooterProgram().
   - Fungsi berpenilai kembali dipakai untuk komputasi murni dan penyedia data:
     a. hitungSubtotal(harga: int, kuantitas: int) -> int
     b. hitungKembalian(total_tagihan: int, uang_bayar: int) -> int
     c. dapatkanWaktuSistem() -> str (format Indonesia: dd-mm-yyyy HH:mm:ss)
2. Clean Main Orchestrator:
   Fungsi main() tidak lagi menghitung perkalian/pengurangan moneter secara mentah,
   melainkan mendelegasikan perhitungan ke fungsi modular dan mengorkestrasi sesi
   kasir multi-pelanggan.
3. Klarifikasi Paradigma & Komparasi C++ (Aturan 13):
   - Sama seperti C++, di Python kita dapat langsung menulis fungsi top-level dengan
     kata kunci 'def' secara prosedural TANPA wajib membungkus kode dalam 'class'
     (berbeda dengan Java atau C# yang mewajibkan class pembungkus sejak baris pertama).
   - Pada tahap ini kita BELUM menerapkan PBO murni (Object/Class). Variabel lokal
     yang berdiri sendiri di versi prosedural ini kelak berevolusi menjadi
     Atribut/Field, sedangkan prosedur & fungsi kelak menjadi Method di Seri 3a.
   - Python bersifat dynamically typed (tidak wajib menuliskan tipe data di depan
     variabel seperti 'int' atau 'string' di C++), namun sejak Python 3.5+ kita bisa
     menambahkan Type Hints ('-> int', ': str') sebagai dokumentasi modern.

STANDAR PENAMAAN INTERNASIONAL (PEP 8 - PYTHON NAMING CONVENTIONS):
1. Fungsi & Variabel Lokal : snake_case (huruf kecil dipisah garis bawah), misalnya
                             'total_tagihan', 'uang_bayar', 'qty_beli'.
2. Konstanta Tingkat Modul : UPPER_SNAKE_CASE, misalnya 'JUMLAH_MASTER', 'MAX_KERANJANG'.
3. Class (untuk Seri 3a+)  : PascalCase / CapWords (contoh kelak di PBO: KasirToko).
4. Catatan Kompromi Penamaan Kontrak Lintas Bahasa (Aturan 12 vs PEP 8):
   - Konstanta identitas wajib Aturan 12 (namaPengembang, namaMahasiswa, npmMahasiswa,
     kelasMahasiswa, versiProgram) serta nama prosedur/fungsi kontrak utama
     (tampilkanHeaderProgram, tampilkanEtalase, cetakLaporanRekapitulasi,
     tampilkanFooterProgram, hitungSubtotal, hitungKembalian, dapatkanWaktuSistem)
     sengaja memakai camelCase agar seragam dengan acuan baseline C++ dan mudah
     dicocokkan lintas 9 bahasa pemrograman di proyek ini.

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
- Contoh dosen ini HANYA memuat tepat 4 produk acak (gabungan ganjil-genap):
  BRG03 (Minyak Goreng Sawit), BRG14 (Deterjen Bubuk Bersih),
  BRG07 (Teh Celup Melati), dan BRG20 (Air Mineral Galon).
- Dua atribut inventaris (jumlah persediaan barang dan ukuran kemasan) sengaja
  dihilangkan agar dianalisis dan dilengkapi oleh mahasiswa menjadi 10 barang.
- Fitur lanjutan (diskon NPM, pemformatan titik Rupiah, audit persediaan kritis,
  prosedur reset keranjang, dan prosedur cetak struk khusus) menjadi tugas mandiri.
============================================================================
"""

import sys  # Modul standar sistem untuk aliran I/O (stdin/stdout/stderr) & sys.exit(1); padanan <iostream> + return code di C++
from datetime import datetime  # Pustaka waktu modern Python untuk membaca jam lokal & memformat tanggal (padanan <ctime> + <sstream> di C++)

# Konstanta batas etalase & keranjang mengikuti konvensi UPPER_SNAKE_CASE PEP 8
JUMLAH_MASTER = 4
MAX_KERANJANG = 20


# ============================================================================
# DEKLARASI PROSEDUR MODULAR (TANPA RETURN / MENGEMBALIKAN None)
# ============================================================================

def cetakGarisPemisah(karakter: str = "=", panjang: int = 75) -> None:
    """
    Prosedur 1: cetakGarisPemisah
    Mencetak garis pembatas antarmuka secara dinamis agar kode tetap ringkas (DRY).
    Di Python, ekspresi (karakter * panjang) langsung menggandakan teks tanpa butuh
    perulangan 'for' seperti pada C++.
    """
    # Fungsi print() di Python adalah padanan langsung dari 'cout << ... << endl;' di C++
    print(karakter * panjang)


def tampilkanHeaderProgram(
    namaPengembang: str,
    namaMahasiswa: str,
    npmMahasiswa: str,
    kelasMahasiswa: str,
    versiProgram: str,
) -> None:
    """
    Prosedur 2: tampilkanHeaderProgram
    Mencetak spanduk pembuka toko dan watermark identitas wajib Aturan 12.
    """
    cetakGarisPemisah("=", 75)
    # f-string (f"...") memungkinkan menyisipkan variabel langsung di dalam kurung kurawal {}, jauh lebih ringkas daripada operator << berantai di C++
    print(f"             SISTEM KASIR WARUNG MAKMUR JAYA ({versiProgram})")
    print("    Modul Fungsi Berpenilai Kembali, Prosedur Modular, & Waktu Sistem")
    cetakGarisPemisah("=", 75)
    print(f"Pengembang : {namaPengembang}")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"NPM        : {npmMahasiswa}")
    print(f"Nama       : {namaMahasiswa}")
    print(f"Status     : Baseline Dosen {versiProgram} (Prosedural Modular)")
    cetakGarisPemisah("-", 75)
    print()


def tampilkanEtalase(
    kode: list[str],
    nama: list[str],
    kategori: list[str],
    harga: list[int],
    jumlah_master: int,
) -> None:
    """
    Prosedur 3: tampilkanEtalase
    Mencetak tabel katalog produk 5 kolom (No, Kode, Nama Barang, Kategori, Harga).
    Catatan komparasi C++: list di Python menyimpan panjangnya sendiri (len()), tetapi
    parameter jumlah_master tetap dikirim agar seragam dengan prosedur C++ yang
    mengalami 'array decay' menjadi pointer.
    """
    print("DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:")
    # Format specifier '<4', '<10', '>14' di f-string Python adalah padanan langsung dari left/right + setw() milik <iomanip> di C++!
    print(
        f"{'No':<4}"
        f"{'Kode':<10}"
        f"{'Nama Barang':<26}"
        f"{'Kategori':<16}"
        f"{'Harga Satuan':>14}"
    )
    cetakGarisPemisah("-", 75)

    for i in range(jumlah_master):
        print(
            f"{(i + 1):<4}"
            f"{kode[i]:<10}"
            f"{nama[i]:<26}"
            f"{kategori[i]:<16}"
            f"{'Rp ':>6}{harga[i]:>8}"
        )
    cetakGarisPemisah("-", 75)


def cetakLaporanRekapitulasi(
    namaPengembang: str,
    waktu_penutupan: str,
    total_pelanggan_shift: int,
    total_omset_shift: int,
) -> None:
    """
    Prosedur 4: cetakLaporanRekapitulasi
    Mencetak laporan penutupan shift harian kasir setelah seluruh transaksi selesai.
    """
    cetakGarisPemisah("=", 75)
    print("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR")
    print("                         WARUNG MAKMUR JAYA")
    cetakGarisPemisah("-", 75)
    print(f"{'Penanggung Jawab Kasir':<28}: {namaPengembang}")
    print(f"{'Waktu Penutupan Shift':<28}: {waktu_penutupan}")
    print(f"{'Jumlah Pelanggan Dilayani':<28}: {total_pelanggan_shift} Transaksi")
    print(f"{'Total Omset Penjualan':<28}: Rp {total_omset_shift}")
    print(f"{'Status Operasional Kasir':<28}: SHIFT SELESAI (KASIR RESMI DITUTUP)")
    cetakGarisPemisah("=", 75)


def tampilkanFooterProgram(
    namaPengembang: str,
    namaMahasiswa: str,
    npmMahasiswa: str,
    kelasMahasiswa: str,
    versiProgram: str,
) -> None:
    """
    Prosedur 5: tampilkanFooterProgram
    Mencetak kebijakan toko serta identitas pengembang & mahasiswa di akhir eksekusi.
    """
    print()
    cetakGarisPemisah("=", 75)
    print("               TERIMA KASIH ATAS KUNJUNGAN ANDA")
    print("          Barang yang sudah dibeli dapat ditukar dalam")
    print("             waktu maksimal 1x24 jam dengan struk sah.")
    cetakGarisPemisah("-", 75)
    print(f"Pengembang : {namaPengembang}")
    print(f"Kelas      : {kelasMahasiswa}")
    print(f"NPM        : {npmMahasiswa}")
    print(f"Nama       : {namaMahasiswa}")
    print(f"Versi      : {versiProgram} (Sesi Kasir Berakhir Aman)")
    cetakGarisPemisah("=", 75)


# ============================================================================
# DEKLARASI FUNGSI BERPENILAI KEMBALI (RETURN VALUE FUNCTIONS)
# ============================================================================

def hitungSubtotal(harga: int, kuantitas: int) -> int:
    """
    Fungsi 1: hitungSubtotal (Pure Function)
    Menghitung perkalian harga satuan dan kuantitas belanja lalu mengembalikan hasilnya.
    """
    return harga * kuantitas


def hitungKembalian(total_tagihan: int, uang_bayar: int) -> int:
    """
    Fungsi 2: hitungKembalian (Pure Function)
    Menghitung selisih uang pembayaran pelanggan dengan total tagihan akhir.
    """
    return uang_bayar - total_tagihan


def dapatkanWaktuSistem() -> str:
    """
    Fungsi 3: dapatkanWaktuSistem
    Membaca jam sistem komputer dan memformatnya ke pola Indonesia: dd-mm-yyyy HH:mm:ss.
    Berbeda dengan C++ (<ctime>) yang memakai tm_mon + 1 dan tm_year + 1900,
    metode .strftime() pada datetime Python langsung menghasilkan format presisi 2 digit.
    """
    waktu_sekarang = datetime.now()
    return waktu_sekarang.strftime("%d-%m-%Y %H:%M:%S")


# ============================================================================
# HELPER INPUT MODULAR (PADANAN PERILAKU std::cin >> int DI C++)
# ============================================================================

def bacaInteger(token_buffer: list[str]) -> int:
    """
    Membaca satu bilangan bulat dari stdin dengan perilaku token-per-token seperti
    'cin >> angka' di C++. Jika aliran input terputus (EOF), program keluar dengan
    kode galat fatal sys.exit(1).
    """
    while True:
        while not token_buffer:
            baris = sys.stdin.readline()
            if baris == "":
                raise EOFError("Aliran input (stdin) berakhir tak terduga (EOF).")
            potongan = baris.split()
            if potongan:
                token_buffer.extend(potongan)

        token = token_buffer.pop(0)
        try:
            return int(token)
        except ValueError:
            print("[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ", end="", flush=True)


def jalankanSesiTransaksi(
    kode_barang: list[str],
    nama_barang: list[str],
    kategori_barang: list[str],
    harga_barang: list[int],
    nomor_pelanggan: int,
    namaMahasiswa: str,
    npmMahasiswa: str,
    token_buffer: list[str],
) -> int:
    """
    Menjalankan satu siklus transaksi pelanggan secara utuh dan mengembalikan
    total tagihan akhir untuk diakumulasikan ke omset shift kasir.
    """
    # Buffer keranjang belanja sementara di RAM (reset bersih tiap sesi baru)
    keranjang_index_barang: list[int] = []
    keranjang_qty: list[int] = []
    keranjang_subtotal: list[int] = []

    waktu_transaksi = dapatkanWaktuSistem()

    print(f">>> MEMULAI TRANSAKSI PELANGGAN KE-{nomor_pelanggan} <<<")
    print(f"Waktu Sistem : {waktu_transaksi}")
    cetakGarisPemisah("-", 75)

    tampilkanEtalase(kode_barang, nama_barang, kategori_barang, harga_barang, JUMLAH_MASTER)

    # Pengisian keranjang dinamis ('while' loop)
    lanjut_belanja = 1
    while lanjut_belanja == 1:
        if len(keranjang_index_barang) >= MAX_KERANJANG:
            print(f"[Pemberitahuan]: Kapasitas keranjang penuh (Maksimal {MAX_KERANJANG} item)!")
            break

        # Parameter end="", flush=True membuat kursor input tetap di baris yang sama seperti 'cout << "..."; cin >> ...;' di C++
        print(f"\nPilih Nomor Barang (1 - {JUMLAH_MASTER}) : ", end="", flush=True)
        nomor_pilihan = bacaInteger(token_buffer)

        # Menu Guarding: Pastikan nomor barang valid dalam rentang 1..JUMLAH_MASTER
        while nomor_pilihan < 1 or nomor_pilihan > JUMLAH_MASTER:
            print(
                f"[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai {JUMLAH_MASTER} : ",
                end="",
                flush=True,
            )
            nomor_pilihan = bacaInteger(token_buffer)

        index_dipilih = nomor_pilihan - 1
        print("Masukkan Jumlah Kuantitas Beli : ", end="", flush=True)
        qty_beli = bacaInteger(token_buffer)

        # Menu Guarding: Pastikan kuantitas minimal 1 unit
        while qty_beli <= 0:
            print("[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ", end="", flush=True)
            qty_beli = bacaInteger(token_buffer)

        # Delegasikan perhitungan subtotal ke fungsi hitungSubtotal() (bukan rumus terbuka)
        subtotal_item = hitungSubtotal(harga_barang[index_dipilih], qty_beli)

        keranjang_index_barang.append(index_dipilih)
        keranjang_qty.append(qty_beli)
        keranjang_subtotal.append(subtotal_item)

        print(
            f">> Item berhasil ditambahkan: {nama_barang[index_dipilih]} "
            f"({qty_beli} x Rp {harga_barang[index_dipilih]}) = Rp {subtotal_item}"
        )

        print("Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ", end="", flush=True)
        lanjut_belanja = bacaInteger(token_buffer)

        while lanjut_belanja != 1 and lanjut_belanja != 0:
            print(
                "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ",
                end="",
                flush=True,
            )
            lanjut_belanja = bacaInteger(token_buffer)

    # Hitung total kotor dari akumulasi keranjang memakai fungsi bawaan sum()
    total_belanja_kotor = sum(keranjang_subtotal)

    # Pada baseline dosen, diskon bernilai 0 (diskon NPM dikerjakan mahasiswa)
    diskon_belanja = 0
    total_tagihan_akhir = total_belanja_kotor - diskon_belanja

    print()
    cetakGarisPemisah("=", 75)
    print("RINGKASAN PEMBAYARAN KONSUMEN")
    cetakGarisPemisah("-", 75)
    print(f"{'Total Belanja Kotor':<28}: Rp {total_belanja_kotor}")
    print(f"{'Diskon Belanja':<28}: Rp {diskon_belanja}")
    print(f"{'Total Tagihan Akhir':<28}: Rp {total_tagihan_akhir}")
    cetakGarisPemisah("-", 75)

    # Pembayaran tunai & validasi uang kurang via 'while' loop
    print("Masukkan Uang Pembayaran Tunai : Rp ", end="", flush=True)
    uang_bayar = bacaInteger(token_buffer)

    while uang_bayar < total_tagihan_akhir:
        selisih_kurang = total_tagihan_akhir - uang_bayar
        print(f"[Peringatan]: Uang pembayaran kurang sebesar Rp {selisih_kurang}!")
        print("Masukkan kembali uang tunai yang mencukupi : Rp ", end="", flush=True)
        uang_bayar = bacaInteger(token_buffer)

    # Delegasikan perhitungan kembalian ke fungsi hitungKembalian()
    uang_kembalian = hitungKembalian(total_tagihan_akhir, uang_bayar)
    print(f"Uang Kembalian Konsumen          : Rp {uang_kembalian}")
    print()

    # Cetak nota struk belanja sesi ini
    cetakGarisPemisah("=", 75)
    print("                      WARUNG MAKMUR JAYA")
    print("                 NOTA RESMI PENJUALAN RITEL")
    print(f"Waktu Transaksi : {waktu_transaksi}")
    print(f"Kasir Bertugas  : {namaMahasiswa} ({npmMahasiswa})")
    cetakGarisPemisah("-", 75)
    print(
        f"{'No':<4}"
        f"{'Nama Barang':<26}"
        f"{'Qty':<8}"
        f"{'Harga':>14}"
        f"{'Subtotal':>18}"
    )
    cetakGarisPemisah("-", 75)

    for i in range(len(keranjang_index_barang)):
        idx = keranjang_index_barang[i]
        print(
            f"{(i + 1):<4}"
            f"{nama_barang[idx]:<26}"
            f"{keranjang_qty[i]:<8}"
            f"{'Rp ':>6}{harga_barang[idx]:>8}"
            f"{'Rp ':>7}{keranjang_subtotal[i]:>11}"
        )

    cetakGarisPemisah("-", 75)
    print(f"{'Total Tagihan Akhir':<38}: Rp {total_tagihan_akhir}")
    print(f"{'Uang Pembayaran Tunai':<38}: Rp {uang_bayar}")
    print(f"{'Uang Kembalian':<38}: Rp {uang_kembalian}")
    cetakGarisPemisah("=", 75)
    print()

    return total_tagihan_akhir


# ============================================================================
# FUNGSI UTAMA (MAIN ORCHESTRATOR)
# ============================================================================

def main() -> None:
    # Pastikan output terminal memakai UTF-8 dan EOL '\n' konsisten lintas OS
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", newline="\n")

    # --------------------------------------------------------------------
    # 1. IDENTITAS TEMPLATE WAJIB (ATURAN 12 - WATERMARKING)
    # --------------------------------------------------------------------
    namaPengembang = "Rakhmat Dedi G"
    namaMahasiswa  = "Budi Santoso"
    npmMahasiswa   = "22081010099"
    kelasMahasiswa = "IF-26-PBO"
    versiProgram   = "Versi 2a20"

    # --------------------------------------------------------------------
    # 2. DATA MASTER INVENTARIS TOKO (CONTOH DOSEN: 4 PRODUK ACAK)
    # --------------------------------------------------------------------
    # Komposisi 4 barang acak (campuran ganjil & genap, non-sekuensial):
    # 1. BRG03: Minyak Goreng Sawit    (No. 3 Ganjil)  - Rp 35.000
    # 2. BRG14: Deterjen Bubuk Bersih  (No. 14 Genap)  - Rp 19.500
    # 3. BRG07: Teh Celup Melati       (No. 7 Ganjil)  - Rp 8.000
    # 4. BRG20: Air Mineral Galon      (No. 20 Genap)  - Rp 20.000
    kode_barang     = ["BRG03", "BRG14", "BRG07", "BRG20"]
    nama_barang     = [
        "Minyak Goreng Sawit",
        "Deterjen Bubuk Bersih",
        "Teh Celup Melati",
        "Air Mineral Galon",
    ]
    kategori_barang = ["Sembako", "Perlengkapan", "Minuman", "Minuman"]
    harga_barang    = [35000, 19500, 8000, 20000]

    # Akumulator rekapitulasi shift kasir lintas sesi
    total_pelanggan_shift = 0
    total_omset_shift = 0
    token_buffer: list[str] = []

    try:
        # Tampilkan Header pembuka program beserta identitas Aturan 12
        tampilkanHeaderProgram(
            namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram
        )

        # --------------------------------------------------------------------
        # 3. SIKLUS TRANSAKSI MULTI-PELANGGAN (SIMULASI DO-WHILE LOOP)
        # --------------------------------------------------------------------
        # Catatan Aturan 13: Python tidak memiliki sintaks 'do { ... } while (...)' seperti C++.
        # Padanannya adalah 'while True:' dengan pemeriksaan kondisi berhenti di bagian bawah!
        while True:
            total_tagihan_sesi = jalankanSesiTransaksi(
                kode_barang,
                nama_barang,
                kategori_barang,
                harga_barang,
                total_pelanggan_shift + 1,
                namaMahasiswa,
                npmMahasiswa,
                token_buffer,
            )

            # Akumulasi statistik shift kasir
            total_pelanggan_shift += 1
            total_omset_shift += total_tagihan_sesi

            print(
                "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
                end="",
                flush=True,
            )
            lanjut_sesi = bacaInteger(token_buffer)

            while lanjut_sesi != 1 and lanjut_sesi != 0:
                print(
                    "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ",
                    end="",
                    flush=True,
                )
                lanjut_sesi = bacaInteger(token_buffer)
            print()

            if lanjut_sesi != 1:
                break

        # --------------------------------------------------------------------
        # 4. PENUTUPAN SHIFT & FOOTER PROGRAM
        # --------------------------------------------------------------------
        cetakLaporanRekapitulasi(
            namaPengembang,
            dapatkanWaktuSistem(),
            total_pelanggan_shift,
            total_omset_shift,
        )
        tampilkanFooterProgram(
            namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram
        )
    except (EOFError, OSError) as galat:
        print(f"[Error Fatal]: Terjadi kegagalan I/O pada sesi kasir: {galat}", file=sys.stderr)
        sys.exit(1)


# Entry point resmi Python: menjaga agar main() hanya berjalan saat file dieksekusi langsung
if __name__ == "__main__":
    main()


"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 2a20):
   [Mulai]
     -> if __name__ == "__main__": main()
     -> tampilkanHeaderProgram(...)
     -> while True: (simulasi do-while multi-pelanggan)
          jalankanSesiTransaksi(...) -> dapatkanWaktuSistem() -> tampilkanEtalase(...)
          -> while lanjut_belanja == 1: input + menu guarding -> hitungSubtotal(...)
          -> hitung total kotor & validasi bayar tunai -> hitungKembalian(...)
          -> cetak nota belanja -> akumulasi total_pelanggan_shift & total_omset_shift
        if lanjut_sesi != 1: break
     -> cetakLaporanRekapitulasi(...)
     -> tampilkanFooterProgram(...)
   [Selesai]

2. DEEP-DIVE PUSTAKA & FITUR BARU (FIRST-INTRODUCTION RULE - ATURAN 21):
   a. from datetime import datetime:
      - Mengimpor kelas/objek 'datetime' dari modul standar 'datetime' milik Python.
      - datetime.now() mengambil jam lokal komputer saat ini sebagai objek waktu utuh,
        lalu .strftime("%d-%m-%Y %H:%M:%S") memformatnya langsung ke pola Indonesia.
      - Perbandingan dengan C++: di C++ (<ctime>), programmer harus membongkar struct
        'tm' dan menambahkan +1 pada tm_mon (karena 0..11) serta +1900 pada tm_year, lalu
        merangkainya via ostringstream + setfill('0'). Python menyederhanakan langkah
        tersebut menjadi satu pemanggilan .strftime().
   b. import sys & sys.exit(1):
      - Modul 'sys' memberi akses langsung ke runtime Python (sys.stdin, sys.stdout,
        sys.stderr, dan sys.exit).
      - Jika aliran input terputus mendadak (EOFError) atau terjadi galat I/O fatal,
        sys.exit(1) menghentikan program sambil mengirim exit code 1 ke sistem operasi
        (padanan 'return 1;' di fungsi main() C++).
   c. Pemformatan Kolom via f-string ({teks:<26}, {angka:>8}):
      - Tanda '<' berarti rata kiri (padanan 'left << setw(N)' di C++ <iomanip>),
        sedangkan '>' berarti rata kanan (padanan 'right << setw(N)').
      - Keunggulannya dibanding cout C++: f-string hanya berlaku lokal pada ekspresi
        tersebut, sehingga tidak ada risiko state perataan bocor ke baris berikutnya!

3. PROSEDUR (None) VS FUNGSI BERPENILAI KEMBALI & SIMULASI DO-WHILE:
   - Secara teknis di Python, semua subprogram didefinisikan dengan 'def'. Subprogram
     tanpa perintah 'return <nilai>' secara otomatis mengembalikan objek 'None'
     (berperan sebagai Prosedur / void di C++).
   - Fungsi berpenilai kembali (hitungSubtotal, hitungKembalian, dapatkanWaktuSistem)
     mengembalikan nilai konkret lewat 'return' agar mudah diuji terpisah (unit test).
   - Karena Python tidak menyediakan sintaks 'do { ... } while (...)' seperti C++,
     pola 'while True: ... if kondisi_berhenti: break' adalah idiom resmi Python
     untuk menjamin badan loop selalu dieksekusi minimal satu kali.

4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Lupa menambahkan 'end=""' pada print() sebelum input, sehingga prompt muncul
     di atas dan kursor input turun ke baris baru (berbeda dengan 'cout <<' C++).
   - Menuliskan '%m' (bulan 2 digit) tertukar dengan '%M' (menit 2 digit) di dalam
     strftime("%d-%m-%Y %H:%M:%S") — huruf kapital dan kecil di format tanggal sangat
     berpengaruh!
   - Salah indentasi (spasi vs tab) di blok try/while/if, karena Python menentukan
     batas blok kode dari indentasi (4 spasi PEP 8), bukan kurung kurawal '{ }'.
   - Lupa mengonversi hasil baca teks dari stdin menjadi int() sebelum perkalian;
     di Python, "5000" * 2 tidak menghasilkan 10000 melainkan string "50005000"!
============================================================================
"""
