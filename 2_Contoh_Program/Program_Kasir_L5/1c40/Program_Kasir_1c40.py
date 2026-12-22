"""
============================================================================
Nama Program : Program Kasir Warung Makmur Jaya
Versi        : 1c40 (Metode Pembayaran, Biaya Admin, & Diskon Belanja) - Edisi Python
Bahasa       : Python 3.12 (Dynamically Typed, Interpreted)
Target UI    : CustomTkinter / PyQt / Flet (Aplikasi Desktop Cepat)
============================================================================

DESKRIPSI VERSI 1c40:
Melanjutkan Versi 1c30 (keranjang statis multi-item), pada Versi 1c40 ini
sistem kasir berevolusi menangani LOGIKA BISNIS FINANSIAL LENGKAP sebelum
masuk ke materi Perulangan (Looping) di Versi 1d:
1. Evaluasi Diskon Belanja menggunakan percabangan rentang (if-else).
2. Pemilihan Metode Pembayaran diskrit menggunakan percabangan multi-arah
   (match-case di Python 3.10+, setara switch-case di C++) beserta Biaya Admin.
3. Operasi aritmetika tipe data campuran (int dan float) dengan pembulatan
   presisi round() serta konversi eksplisit int().
4. Perhitungan Total Tagihan Akhir (Grand Total) dan Uang Kembalian.

EDUKASI STANDAR PENAMAAN INTERNASIONAL (PEP 8 - PYTHON STYLE GUIDE):
1. Variabel lokal & fungsi wajib memakai 'snake_case' (huruf kecil dipisah
   garis bawah, contoh: barang_string, total_belanja_kotor, biaya_admin,
   uang_kembalian, def main():).
2. Konstanta bisnis wajib memakai 'UPPER_SNAKE_CASE' (contoh:
   BATAS_MIN_DISKON, TARIF_DISKON_5, BIAYA_ADMIN_QRIS).
3. Nama Class nanti pada Versi 3a memakai 'PascalCase'.
4. Variabel identitas template Aturan 12 (nama_pengembang, nama_mahasiswa,
   npm_mahasiswa, kelas_mahasiswa, versi_program) mengikuti konvensi PEP 8
   'snake_case' agar tetap konsisten dan mudah diisi oleh mahasiswa.

KLARIFIKASI PARADIGMA & KOMPARASI DENGAN BASELINE C++ (ATURAN 13):
- Output Terminal: Fungsi print() dengan f-string di Python adalah padanan
  langsung dari perintah cout << ... << endl; di C++.
- Tipe Data Dinamis: Python tidak mendeklarasikan int/double/string secara
  eksplisit di depan variabel (Dynamically Typed), berbeda dengan C++ yang
  Statically Typed.
- Struktur Prosedural: Seperti C++, Python dapat langsung mendefinisikan
  fungsi def main(): tanpa membungkus kode ke dalam sebuah class (berbeda
  dengan Java atau C#).
- Transisi Terminologi PBO: Seluruh data saat ini masih berupa VARIABEL lokal
  independen (belum menjadi ATRIBUT milik objek), dan blok main() masih
  berupa FUNGSI prosedural (belum menjadi METHOD di dalam sebuah Class).

METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
Contoh dosen ini sengaja dibatasi pada:
- 3 produk master (B001, B002, B003) tanpa atribut kemasan, ukuran, & stok.
- Keranjang statis 2 slot belanja (Slot 1 & Slot 2).
- Diskon tunggal (>= Rp 100.000 mendapat 5%) & 2 opsi metode bayar (Tunai, QRIS).
Mahasiswa wajib melengkapi inventaris, menambahkan atribut yang dihilangkan
(dengan akhiran NPM masing-masing), memperluas slot belanja, membuat diskon
bertingkat (10% / 5% / 0%), menambah metode Transfer Bank & Kartu Debit, serta
validasi uang bayar kurang.
============================================================================
"""


def main() -> None:
    """Titik masuk utama program kasir prosedural Versi 1c40."""
    # ========================================================================
    # 0. WATERMARKING IDENTITAS & KONSTANTA BISNIS (ATURAN 12)
    # ========================================================================
    # Variabel template identitas resmi untuk Header & Footer terminal
    nama_pengembang = "Rakhmat Dedi G"
    nama_mahasiswa = "Budi Santoso"
    npm_mahasiswa = "22081010099"
    kelas_mahasiswa = "IF-26-PBO"
    versi_program = "Versi 1c40"

    # Konstanta aturan bisnis baseline (UPPER_SNAKE_CASE sesuai PEP 8)
    BATAS_MIN_DISKON = 100000
    TARIF_DISKON_5 = 0.05
    BIAYA_ADMIN_TUNAI = 0
    BIAYA_ADMIN_QRIS = 1000

    # ========================================================================
    # 1. MASTER DATA INVENTARIS (LIST 2-DIMENSI HOMOGEN)
    # ========================================================================
    # Matriks Teks: 3 baris produk x 4 kolom atribut dasar
    # Kolom: [0]=Kode, [1]=Nama Barang, [2]=Merk, [3]=Kategori
    # (Atribut kemasan, ukuran, dan stok sengaja dihilangkan untuk latihan)
    barang_string = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"],
    ]

    # Matriks Angka: 3 baris produk x 1 kolom harga per item (Rupiah)
    barang_int = [
        [75000],
        [18000],
        [28000],
    ]

    # ========================================================================
    # 2. MENAMPILKAN HEADER TERMINAL & IDENTITAS (ATURAN 12)
    # ========================================================================
    # Padanan cout << ... << endl; pada C++ menggunakan print() & f-string
    print("======================================================================")
    print(f"WARUNG MAKMUR JAYA - SISTEM KASIR {versi_program} (EDISI PYTHON)")
    print("Modul: Metode Pembayaran, Biaya Admin, & Diskon Belanja")
    print(f"Pengembang / Kasir Resmi : {nama_pengembang}")
    print("======================================================================")
    print("[IDENTITAS MAHASISWA]")
    print(f"Kelas : {kelas_mahasiswa}")
    print(f"NPM   : {npm_mahasiswa}")
    print(f"Nama  : {nama_mahasiswa}")
    print("======================================================================")

    # ========================================================================
    # 3. MENAMPILKAN KATALOG 3 PRODUK PILIHAN DI ETALASE (TANPA LOOPING)
    # ========================================================================
    # Karena materi loop (for/while) baru masuk di Versi 1d, setiap baris
    # list diakses manual via indeks [0], [1], dan [2].
    print("\nDAFTAR PRODUK PILIHAN DI ETALASE:")
    print(
        f"1. [{barang_string[0][0]}] {barang_string[0][1]} "
        f"({barang_string[0][2]}) [{barang_string[0][3]}] - Rp {barang_int[0][0]}"
    )
    print(
        f"2. [{barang_string[1][0]}] {barang_string[1][1]} "
        f"({barang_string[1][2]}) [{barang_string[1][3]}] - Rp {barang_int[1][0]}"
    )
    print(
        f"3. [{barang_string[2][0]}] {barang_string[2][1]} "
        f"({barang_string[2][2]}) [{barang_string[2][3]}] - Rp {barang_int[2][0]}"
    )
    print("======================================================================")

    # ========================================================================
    # 4. PENGISIAN KERANJANG BELANJA STATIS (2 SLOT SEKUENSIAL)
    # ========================================================================
    print("\n[MEMULAI PENGISIAN KERANJANG BELANJA]")

    # --- Slot Belanja 1 ---
    pilihan_kode1 = "B001"  # Simulasi input non-interaktif: Beras Maknyuss
    qty1 = 2                # Membeli 2 item

    nama1 = "Barang Tidak Ditemukan"
    merk1 = "-"
    harga1 = 0

    if pilihan_kode1 == barang_string[0][0]:
        nama1 = barang_string[0][1]
        merk1 = barang_string[0][2]
        harga1 = barang_int[0][0]
    elif pilihan_kode1 == barang_string[1][0]:
        nama1 = barang_string[1][1]
        merk1 = barang_string[1][2]
        harga1 = barang_int[1][0]
    elif pilihan_kode1 == barang_string[2][0]:
        nama1 = barang_string[2][1]
        merk1 = barang_string[2][2]
        harga1 = barang_int[2][0]

    subtotal1 = qty1 * harga1  # 2 * 75000 = 150000

    print("--- Slot Belanja 1 Ditambahkan ---")
    print(f"Item     : [{pilihan_kode1}] {nama1} ({merk1})")
    print(f"Harga    : Rp {harga1}")
    print(f"Kuantitas: {qty1}")
    print(f"Subtotal : Rp {subtotal1}")

    # --- Slot Belanja 2 ---
    pilihan_kode2 = "B002"  # Simulasi input non-interaktif: Gula Pasir
    qty2 = 3                # Membeli 3 item

    nama2 = "Barang Tidak Ditemukan"
    merk2 = "-"
    harga2 = 0

    if pilihan_kode2 == barang_string[0][0]:
        nama2 = barang_string[0][1]
        merk2 = barang_string[0][2]
        harga2 = barang_int[0][0]
    elif pilihan_kode2 == barang_string[1][0]:
        nama2 = barang_string[1][1]
        merk2 = barang_string[1][2]
        harga2 = barang_int[1][0]
    elif pilihan_kode2 == barang_string[2][0]:
        nama2 = barang_string[2][1]
        merk2 = barang_string[2][2]
        harga2 = barang_int[2][0]

    subtotal2 = qty2 * harga2  # 3 * 18000 = 54000

    print("\n--- Slot Belanja 2 Ditambahkan ---")
    print(f"Item     : [{pilihan_kode2}] {nama2} ({merk2})")
    print(f"Harga    : Rp {harga2}")
    print(f"Kuantitas: {qty2}")
    print(f"Subtotal : Rp {subtotal2}")

    # ========================================================================
    # 5. AKUMULASI TOTAL KOTOR & LOGIKA DISKON BELANJA (IF-ELSE RANGE)
    # ========================================================================
    # Bayangkan diskon seperti voucher otomatis kasir: jika belanja tembus
    # batas minimum (range >= 100.000), sistem langsung memotong 5%.
    total_belanja_kotor = subtotal1 + subtotal2  # 150000 + 54000 = 204000
    persen_diskon = 0.0

    if total_belanja_kotor >= BATAS_MIN_DISKON:
        persen_diskon = TARIF_DISKON_5
    else:
        persen_diskon = 0.0

    # [BARU 1c40 - Aturan 21] round() membulatkan hasil float ke bilangan bulat terdekat sebelum dikonversi int()
    nominal_diskon = int(round(total_belanja_kotor * persen_diskon))
    total_setelah_diskon = total_belanja_kotor - nominal_diskon  # 204000 - 10200 = 193800

    # ========================================================================
    # 6. PEMILIHAN METODE PEMBAYARAN & BIAYA ADMIN (MATCH-CASE PYTHON 3.10+)
    # ========================================================================
    # Mengapa pakai match-case, bukan if-else? Karena opsi metode bayar
    # berupa pilihan angka pasti/diskrit (1 atau 2), mirip tombol mesin kasir.
    metode_pembayaran = 2  # Simulasi pelanggan memilih metode 2 (QRIS)
    nama_metode = ""
    biaya_admin = 0

    match metode_pembayaran:  # [BARU 1c40 - Aturan 21] Structural pattern matching (padanan switch-case C++ di Python 3.10+)
        case 1:               # [BARU 1c40 - Aturan 21] Cabang opsi 1: pembayaran tunai bebas biaya layanan (tanpa perlu 'break')
            nama_metode = "Tunai (Cash)"
            biaya_admin = BIAYA_ADMIN_TUNAI
        case 2:
            nama_metode = "QRIS (Dompet Digital)"
            biaya_admin = BIAYA_ADMIN_QRIS
        case _:               # [BARU 1c40 - Aturan 21] Wildcard '_' berfungsi seperti 'default:' di C++ sebagai fallback aman
            nama_metode = "Metode Tidak Valid"
            biaya_admin = 0

    # ========================================================================
    # 7. KALKULASI TOTAL TAGIHAN AKHIR (GRAND TOTAL) & UANG KEMBALIAN
    # ========================================================================
    total_tagihan_akhir = total_setelah_diskon + biaya_admin  # 193800 + 1000 = 194800
    uang_bayar = 200000                                       # Simulasi uang diterima dari pelanggan
    uang_kembalian = uang_bayar - total_tagihan_akhir         # 200000 - 194800 = 5200

    # ========================================================================
    # 8. CETAK STRUK BELANJA LENGKAP & FOOTER IDENTITAS (ATURAN 12)
    # ========================================================================
    persen_tampil = int(round(persen_diskon * 100))

    print("\n======================================================================")
    print("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ")
    print("======================================================================")
    print(f"Kasir : {nama_pengembang}")
    print("----------------------------------------------------------------------")
    print(f"1. {nama1} ({merk1})")
    print(f"   {qty1} x Rp {harga1} = Rp {subtotal1}")
    print(f"2. {nama2} ({merk2})")
    print(f"   {qty2} x Rp {harga2} = Rp {subtotal2}")
    print("----------------------------------------------------------------------")
    print(f"TOTAL BELANJA KOTOR       : Rp {total_belanja_kotor}")
    print(f"POTONGAN DISKON ({persen_tampil}%)      : -Rp {nominal_diskon}")
    print(f"TOTAL SETELAH DISKON      : Rp {total_setelah_diskon}")
    print(f"METODE PEMBAYARAN         : {nama_metode}")
    print(f"BIAYA LAYANAN / ADMIN     : +Rp {biaya_admin}")
    print("----------------------------------------------------------------------")
    print(f"TOTAL TAGIHAN AKHIR       : Rp {total_tagihan_akhir}")
    print(f"UANG DITERIMA             : Rp {uang_bayar}")
    print(f"UANG KEMBALIAN            : Rp {uang_kembalian}")
    print("======================================================================")
    print("Terima kasih telah berbelanja di Warung Makmur Jaya!")
    print("======================================================================")
    print("[VERIFIKASI TUGAS MAHASISWA]")
    print(f"Program diselesaikan oleh : {nama_mahasiswa}")
    print(f"NPM                       : {npm_mahasiswa}")
    print(f"Kelas                     : {kelas_mahasiswa}")
    print(f"Versi Program             : {versi_program}")
    print(f"Pengembang Baseline       : {nama_pengembang}")
    print("======================================================================")


if __name__ == "__main__":  # [BARU 1c40 - Aturan 21] Guard standar agar main() hanya jalan saat file dieksekusi langsung
    main()

"""
============================================================================
FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
============================================================================

1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
   [Mulai main()]
     ├──> Inisialisasi identitas Aturan 12 & konstanta tarif bisnis
     ├──> Inisialisasi list 2D barang_string & barang_int (3 produk)
     ├──> Cetak Header Terminal + Identitas Pengembang & Mahasiswa
     ├──> Cetak 3 produk etalase (akses manual indeks 0..2, tanpa loop)
     ├──> [Slot 1] Cocokkan B001 -> qty1=2 x 75000 = subtotal1 (150000)
     ├──> [Slot 2] Cocokkan B002 -> qty2=3 x 18000 = subtotal2 (54000)
     ├──> Akumulasi total_belanja_kotor = 204000
     ├──> [if-else] Cek >= 100000 -> persen_diskon = 0.05 -> nominal_diskon = 10200
     ├──> total_setelah_diskon = 193800
     ├──> [match-case] Metode 2 (QRIS) -> biaya_admin = 1000
     ├──> total_tagihan_akhir = 194800 -> uang_kembalian = 200000 - 194800 = 5200
     ├──> Cetak Struk Belanja & Footer Verifikasi Identitas
     └──> [Selesai main()]

2. DEEP-DIVE FITUR BARU & PEMBEDA BAHASA (ATURAN 21 & 13):
   a) Fungsi Bawaan round() & Konversi int():
      - Tidak seperti C++ yang harus mengimpor <cmath> dan memakai static_cast<int>(),
        Python menyediakan fungsi built-in round() dan int() langsung di namespace
        bawaan (__builtins__).
      - Cara kerja di memori: Perkalian int * float menghasilkan objek float
        (IEEE 754 64-bit). Karena bilangan desimal seperti 0.05 tidak selalu eksak
        di representasi biner, pemotongan langsung dengan int() berisiko meleset
        1 rupiah (misal 10199.9999998 menjadi 10199). Fungsi round() membulatkan
        nilai ke bilangan bulat terdekat sebelum dikonversi int().
      - Catatan teknis penting: Di Python 3, round() memakai aturan "Round Half to
        Even" (Banker's Rounding), misalnya round(2.5) == 2, sedangkan std::round()
        di C++ membulatkan setengah menjauhi nol (round(2.5) == 3).
   b) Percabangan match-case (Python 3.10+) vs switch-case (C++):
      - Sejak Python 3.10, Python memiliki keyword match / case (Structural Pattern
        Matching) sebagai padanan modern dari switch-case di C++.
      - Perbedaan krusial: Di C++ wajib menulis 'break;' di tiap cabang agar tidak
        terjadi fall-through. Di Python, setiap blok 'case' otomatis berhenti begitu
        cocok (tidak pernah fall-through), dan 'case _:' menggantikan 'default:'.
   c) Guard 'if __name__ == "__main__":':
      - Saat file dijalankan langsung via 'python Program_Kasir_1c40.py', variabel
        internal __name__ bernilai "__main__" sehingga fungsi main() dipanggil.
        Jika suatu saat file di-import sebagai modul, main() tidak ikut tereksekusi
        secara tidak sengaja.

3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
   - Salah memakai operator pembagian floor '//' atau salah urutan saat menghitung
     persentase (misal '5 // 100' menghasilkan 0, sama jebakannya dengan '5 / 100'
     di C++!). Selalu gunakan '0.05' atau '5 / 100' (di Python 3, '/' selalu float).
   - Menjalankan script di Python versi lama (< 3.10): sintaks 'match-case' akan
     memicu SyntaxError. Pastikan interpreter adalah Python 3.10 ke atas (target
     proyek ini menggunakan Python 3.12).
   - Inkonsistensi indentasi (mencampur Tab dan Spasi): PEP 8 mewajibkan 4 spasi
     konsisten di setiap blok if/elif/else dan match/case.
   - Lupa mengganti placeholder nama_mahasiswa, npm_mahasiswa, dan kelas_mahasiswa
     saat mengumpulkan tugas, atau lupa menambahkan biaya_admin ke grand total.
============================================================================
"""
