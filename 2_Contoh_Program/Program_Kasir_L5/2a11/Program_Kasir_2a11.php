<?php

/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a11 (Modularisasi Prosedur Berparameter Data) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Command Line Interface / Dynamic Typing)
 * Target UI    : Laravel / MVC Native (Sistem Kasir Web & Backend Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a11:
 * Melanjutkan Versi 2a10 (prosedur dekoratif tanpa parameter), pada Versi 2a11
 * kita naik level ke konsep PARAMETER PASSING (Pelewatan Parameter):
 * 1. Prosedur Dinamis 'cetakGarisPemisah($karakter, $panjang)':
 *    Tidak lagi kaku 65 karakter; pemanggil dapat menentukan simbol dan panjang
 *    garis sesuai kebutuhan lebar tabel (fleksibel & reusable).
 * 2. Prosedur Berparameter Data 'tampilkanEtalase($kode, $nama, $kategori, $harga)':
 *    Blok perulangan pencetakan daftar produk dipindahkan keluar dari 'main()'
 *    ke prosedur terisolasi yang menerima array paralel.
 * 3. Prosedur Header & Footer Berparameter Identitas:
 *    'tampilkanHeaderProgram(...)' dan 'tampilkanFooterProgram(...)' menerima
 *    argumen identitas pengembang, versi, serta watermark biodata mahasiswa.
 * 4. Arsitektur Multi-Session POS & Clean Main:
 *    Fungsi 'main()' kini lebih ramping karena logika tampilan etalase sudah
 *    didelegasikan ke prosedur berparameter. Pencetakan nota struk sengaja
 *    masih diletakkan di 'main()' sebagai baseline pembanding bagi mahasiswa.
 *
 * JEMBATAN PEMAHAMAN C++ KE PHP (KOMPARASI SINTAKS - ATURAN 13):
 * - Output Terminal : 'echo' dan 'sprintf()' di PHP adalah padanan dari
 *   'cout <<' dan manipulator '<iomanip>' ('setw', 'left', 'right') di C++.
 * - Variabel        : Setiap nama variabel di PHP wajib diawali simbol '$'
 *   (contoh: '$totalTagihanAkhir'), berbeda dengan C++ yang memakai tipe
 *   eksplisit di depan nama variabel tanpa tanda '$'.
 * - Array Passing   : Di C++, array mengalami 'array-to-pointer decay' sehingga
 *   wajib mengirim 'int jumlahMaster' terpisah. Di PHP, 'array' adalah struktur
 *   peta terurut cerdas sehingga jumlah elemennya langsung dibaca via 'count()'.
 * - Struktur File   : Seperti C++ (dan berbeda dengan Java/C#), PHP mengizinkan
 *   penulisan fungsi prosedural langsung tanpa harus membungkus file ke 'class'.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - PHP-FIG PSR-1/PSR-12):
 * Mengacu pada standar industri PHP Framework Interop Group (PSR-1 & PSR-12):
 * 1. Fungsi / Prosedur : 'camelCase' diawali kata kerja (verb),
 *                        contoh: cetakGarisPemisah(), tampilkanEtalase().
 * 2. Variabel Lokal    : 'camelCase' konsisten, contoh: $totalTagihanAkhir.
 * 3. Konstanta         : 'UPPER_SNAKE_CASE', contoh: JUMLAH_MASTER, MAX_KERANJANG.
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Berdasarkan PSR-1, konstanta lazimnya ditulis dalam 'UPPER_SNAKE_CASE'.
 * Namun, 5 variabel identitas template Aturan 12 ($namaPengembang,
 * $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram) memakai
 * 'camelCase' sebagai kompromi lintas bahasa agar seragam di seluruh 9 bahasa
 * pemrograman dan mudah dikenali mahasiswa.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD):
 * Contoh program dosen ini murni berupa baseline kasir netral:
 * - Memuat tepat 4 barang acak gabungan ganjil & genap (non-sekuensial):
 *   BRG08 (Susu Kental Manis), BRG01 (Beras Ramos 5kg),
 *   BRG18 (Garam Dapur Beryodium), BRG15 (Pewangi Pakaian Segar).
 * - Atribut Stok Gudang dan Satuan Ukuran SENGAJA DIHILANGKAN agar dianalisis
 *   dan dilengkapi sendiri oleh mahasiswa.
 *
 * TUGAS MAHASISWA (RINGKASAN):
 * 1. Perluas master etalase menjadi tepat 10 barang acak dari 20 produk master.
 * 2. Lengkapi 2 atribut yang hilang (stok bertipe int & satuan bertipe string
 *    dengan akhiran '_NPM').
 * 3. Perbarui prosedur tampilan etalase menjadi 7 kolom, pindahkan pencetakan
 *    struk ke prosedur berparameter mandiri, serta lengkapi prosedur audit stok
 *    kritis dan reset keranjang sesuai modul soal Versi 2a11.
 * 4. Terapkan skema diskon NPM (5% ganjil / 10% genap jika total >= Rp 100.000).
 * 5. Isi variabel identitas template pada Header & Footer terminal.
 * ============================================================================
 */

// ============================================================================
// DEKLARASI PROSEDUR BERPARAMETER DOSEN (SUBPROGRAM FUNCTION VOID)
// ============================================================================

/**
 * Prosedur 1: cetakGarisPemisah
 * Mencetak garis pembatas dengan simbol dan panjang yang bisa dikustomisasi.
 * Aturan 21: 'str_repeat()' menggandakan karakter tanpa perlu loop 'for' manual.
 */
function cetakGarisPemisah(string $karakter = '=', int $panjang = 65): void
{
    echo str_repeat($karakter, $panjang) . "\n"; // Aturan 21: Pakai "\n" eksplisit agar konsisten lintas OS
}

/**
 * Prosedur 2: tampilkanHeaderProgram
 * Mencetak banner pembuka aplikasi kasir beserta watermark identitas lengkap.
 * Komparasi C++: PHP menerapkan Copy-on-Write pada string sehingga pelewatan
 * parameter 'string' tetap hemat memori tanpa perlu sintaks 'const string&'.
 */
function tampilkanHeaderProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    cetakGarisPemisah('=', 75);
    echo "             SISTEM KASIR WARUNG MAKMUR JAYA ({$versiProgram})\n";
    echo "     Modul Modularisasi Prosedur Berparameter Data (Array Paralel)\n";
    cetakGarisPemisah('=', 75);
    // Watermark Identitas Template (Aturan 12)
    echo "Pengembang : {$namaPengembang}\n";
    echo "Versi      : {$versiProgram}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Mahasiswa  : {$namaMahasiswa}\n";
    echo "Status     : Baseline Master V2a11 (Prosedural Menuju PBO)\n";
    cetakGarisPemisah('-', 75);
    echo "\n";
}

/**
 * Prosedur 3: tampilkanEtalase
 * Mencetak daftar inventaris produk 5 kolom dengan menerima array paralel.
 * Komparasi C++: Tidak perlu parameter '$jumlahMaster' terpisah karena PHP
 * langsung membaca panjang array memakai fungsi bawaan 'count($kode)'.
 */
function tampilkanEtalase(
    array $kode,
    array $nama,
    array $kategori,
    array $harga
): void {
    echo "DAFTAR ETALASE PRODUK WARUNG MAKMUR JAYA:\n";
    // Aturan 21: sprintf() dengan %-Ns (rata kiri) & %Ns (rata kanan) adalah padanan setw(N) di C++
    echo sprintf(
        "%-4s%-10s%-26s%-16s%15s\n",
        "No",
        "Kode",
        "Nama Barang",
        "Kategori",
        "Harga Satuan"
    );
    cetakGarisPemisah('-', 75);

    $jumlahMaster = count($kode); // Aturan 21: count() mengembalikan jumlah elemen array
    for ($i = 0; $i < $jumlahMaster; $i++) {
        echo sprintf(
            "%-4d%-10s%-26s%-16s%8s%-7d\n",
            $i + 1,
            $kode[$i],
            $nama[$i],
            $kategori[$i],
            "Rp ",
            $harga[$i]
        );
    }

    cetakGarisPemisah('-', 75);
}

/**
 * Prosedur 4: tampilkanFooterProgram
 * Mencetak ketentuan retur ritel, status penutupan kasir, dan watermark penutup.
 */
function tampilkanFooterProgram(
    string $namaPengembang,
    string $namaMahasiswa,
    string $npmMahasiswa,
    string $kelasMahasiswa,
    string $versiProgram
): void {
    echo "\n";
    cetakGarisPemisah('=', 75);
    echo "                  TERIMA KASIH ATAS KUNJUNGAN ANDA\n";
    echo "             Barang yang sudah dibeli tidak dapat ditukar\n";
    echo "            kecuali ada perjanjian retur maksimal 1x24 jam\n";
    echo "                dengan menyertakan struk transaksi sah.\n";
    cetakGarisPemisah('=', 75);
    echo "Pengembang   : {$namaPengembang} ({$versiProgram})\n";
    echo "Mahasiswa    : {$namaMahasiswa} (NPM: {$npmMahasiswa})\n";
    echo "Kelas        : {$kelasMahasiswa}\n";
    echo "Status Kasir : Shift Ditutup & Rekapitulasi Berhasil Ditampilkan\n";
    cetakGarisPemisah('=', 75);
}

/**
 * Fungsi Utilitas Input: bacaAngka
 * Membaca bilangan bulat valid dari STDIN CLI secara aman.
 * Mengembalikan integer jika valid, atau null jika stream mencapai EOF.
 * Komparasi C++: Menggantikan 'cin >> target' + 'cin.clear()' + 'cin.ignore()'.
 */
function bacaAngka(): ?int
{
    while (true) {
        $baris = fgets(STDIN); // Aturan 21: Membaca satu baris dari STDIN CLI; false menandakan EOF
        if ($baris === false) {
            return null;
        }

        $teks = trim($baris);
        if ($teks === '') {
            continue;
        }

        // Validasi karakter angka bulat opsional bertanda (+ / -) tanpa memicu warning konversi
        $awal = $teks[0];
        $bagianDigit = ($awal === '+' || $awal === '-') ? substr($teks, 1) : $teks;
        if ($bagianDigit !== '' && ctype_digit($bagianDigit)) {
            return (int)$teks;
        }

        echo "[Peringatan]: Input harus berupa angka bulat! Masukkan ulang : ";
    }
}

// ============================================================================
// FUNGSI UTAMA (MAIN) - FLOW ORCHESTRATOR
// ============================================================================

function main(): void
{
    // ====================================================================
    // 1. IDENTITAS TEMPLATE (ATURAN 12) & DATA MASTER (4 PRODUK ACAK)
    // ====================================================================
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 2a11";

    // Komposisi 4 produk acak gabungan ganjil & genap (non-sekuensial):
    // 1. BRG08: Susu Kental Manis     (No. 8  - Genap)  - Rp 12.500
    // 2. BRG01: Beras Ramos 5kg       (No. 1  - Ganjil) - Rp 75.000
    // 3. BRG18: Garam Dapur Beryodium (No. 18 - Genap)  - Rp  4.000
    // 4. BRG15: Pewangi Pakaian Segar (No. 15 - Ganjil) - Rp 16.000
    // *Catatan: Atribut stok dan satuan ukuran sengaja dihilangkan (Missing Code).
    $JUMLAH_MASTER = 4;

    $kodeBarang = ["BRG08", "BRG01", "BRG18", "BRG15"];
    $namaBarang = [
        "Susu Kental Manis",
        "Beras Ramos 5kg",
        "Garam Dapur Beryodium",
        "Pewangi Pakaian Segar",
    ];
    $kategoriBarang = ["Minuman", "Sembako", "Bumbu Dapur", "Perlengkapan"];
    $hargaBarang    = [12500, 75000, 4000, 16000];

    // Identitas Kasir & Jejak Waktu Transaksi Ritel (Format ISO YYYY-MM-DD HH:MM:SS)
    $namaKasir      = $namaPengembang;
    $waktuTransaksi = "2026-11-09 10:30:00";

    // Akumulator Rekapitulasi Harian Shift (hidup selama shift berlangsung)
    $totalPelangganShift = 0;
    $totalOmsetShift     = 0;

    // Panggil Prosedur Header dengan argumen aktual identitas Aturan 12
    tampilkanHeaderProgram(
        $namaPengembang,
        $namaMahasiswa,
        $npmMahasiswa,
        $kelasMahasiswa,
        $versiProgram
    );

    // ====================================================================
    // 2. SIKLUS TRANSAKSI MULTI-PELANGGAN (DO-WHILE LOOP)
    // ====================================================================
    // Komparasi C++: Sintaks 'do { ... } while (...);' di PHP identik dengan C++!
    $lanjutSesi = 0;

    do {
        // Buffer keranjang belanja sementara di RAM (direset di setiap awal sesi)
        $MAX_KERANJANG        = 10;
        $keranjangIndexBarang = [];
        $keranjangQty         = [];
        $keranjangSubtotal    = [];
        $jumlahItemKeranjang  = 0;

        echo ">>> MEMULAI TRANSAKSI PELANGGAN KE-" . ($totalPelangganShift + 1) . " <<<\n";
        echo "Waktu Sistem : {$waktuTransaksi}\n";
        cetakGarisPemisah('-', 75);

        // Panggil Prosedur Berparameter: kirim 4 array paralel ke tampilkanEtalase()
        tampilkanEtalase($kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang);

        // Perulangan Dinamis Pengisian Keranjang Belanja ('while' loop)
        $lanjutBelanja = 1;
        while ($lanjutBelanja === 1) {
            if ($jumlahItemKeranjang >= $MAX_KERANJANG) {
                echo "[Pemberitahuan]: Kapasitas keranjang belanja penuh (Maksimal {$MAX_KERANJANG} item)!\n";
                break;
            }

            echo "\nPilih Nomor Barang (1 - {$JUMLAH_MASTER}) : ";
            $nomorPilihan = bacaAngka();
            if ($nomorPilihan === null) {
                exit(1);
            }

            // Menu Guarding: tolak pilihan di luar 1..$JUMLAH_MASTER
            while ($nomorPilihan < 1 || $nomorPilihan > $JUMLAH_MASTER) {
                echo "[Peringatan]: Nomor barang tidak valid! Masukkan angka 1 sampai {$JUMLAH_MASTER} : ";
                $nomorPilihan = bacaAngka();
                if ($nomorPilihan === null) {
                    exit(1);
                }
            }

            $indexDipilih = $nomorPilihan - 1;
            echo "Masukkan Jumlah Kuantitas Beli : ";
            $qtyBeli = bacaAngka();
            if ($qtyBeli === null) {
                exit(1);
            }

            // Validasi Kuantitas Positif (>= 1)
            while ($qtyBeli <= 0) {
                echo "[Peringatan]: Kuantitas beli minimal 1 unit! Masukkan ulang : ";
                $qtyBeli = bacaAngka();
                if ($qtyBeli === null) {
                    exit(1);
                }
            }

            // Simpan entri ke array keranjang
            $subtotalItem = $hargaBarang[$indexDipilih] * $qtyBeli;
            $keranjangIndexBarang[] = $indexDipilih;
            $keranjangQty[]         = $qtyBeli;
            $keranjangSubtotal[]    = $subtotalItem;
            $jumlahItemKeranjang++;

            echo "-> Berhasil ditambahkan: {$namaBarang[$indexDipilih]} ({$qtyBeli} unit) = Rp {$subtotalItem}\n";

            // Konfirmasi tambah item lagi
            echo "Tambah barang belanjaan lain? (1 = Ya, 0 = Selesai/Bayar) : ";
            $lanjutBelanja = bacaAngka();
            if ($lanjutBelanja === null) {
                exit(1);
            }

            while ($lanjutBelanja !== 1 && $lanjutBelanja !== 0) {
                echo "[Peringatan]: Input tidak valid! Masukkan angka 1 (Ya) atau 0 (Selesai) : ";
                $lanjutBelanja = bacaAngka();
                if ($lanjutBelanja === null) {
                    exit(1);
                }
            }
        }

        // Kalkulasi Total Belanja & Ringkasan Pembayaran
        $totalBelanjaKotor = 0;
        for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
            $totalBelanjaKotor += $keranjangSubtotal[$i];
        }

        // Pada baseline dosen netral, diskon = 0 (mahasiswa menerapkan diskon NPM)
        $diskonBelanja     = 0;
        $totalTagihanAkhir = $totalBelanjaKotor - $diskonBelanja;

        echo "\n";
        cetakGarisPemisah('=', 75);
        echo "RINGKASAN PEMBAYARAN KONSUMEN\n";
        cetakGarisPemisah('-', 75);
        echo sprintf("%-28s: Rp %d\n", "Total Belanja Kotor", $totalBelanjaKotor);
        echo sprintf("%-28s: Rp %d\n", "Diskon Belanja", $diskonBelanja);
        echo sprintf("%-28s: Rp %d\n", "Total Tagihan Akhir", $totalTagihanAkhir);
        cetakGarisPemisah('-', 75);

        // Pembayaran Tunai & Validasi Underpayment
        echo "Masukkan Uang Pembayaran Tunai : Rp ";
        $uangBayar = bacaAngka();
        if ($uangBayar === null) {
            exit(1);
        }

        while ($uangBayar < $totalTagihanAkhir) {
            $selisihKurang = $totalTagihanAkhir - $uangBayar;
            echo "[Peringatan]: Uang pembayaran kurang sebesar Rp {$selisihKurang}!\n";
            echo "Masukkan kembali uang tunai yang mencukupi : Rp ";
            $uangBayar = bacaAngka();
            if ($uangBayar === null) {
                exit(1);
            }
        }

        $uangKembalian = $uangBayar - $totalTagihanAkhir;
        echo "Uang Kembalian Konsumen          : Rp {$uangKembalian}\n\n";

        // Cetak Nota Struk Belanja (baseline masih di main sebagai pembanding)
        cetakGarisPemisah('=', 75);
        echo "                           WARUNG MAKMUR JAYA\n";
        echo "                      NOTA RESMI PENJUALAN RITEL\n";
        echo "Waktu Transaksi : {$waktuTransaksi}\n";
        echo "Kasir Bertugas  : {$namaKasir}\n";
        cetakGarisPemisah('-', 75);
        echo sprintf(
            "%-4s%-26s%-8s%14s%18s\n",
            "No",
            "Nama Barang",
            "Qty",
            "Harga",
            "Subtotal"
        );
        cetakGarisPemisah('-', 75);

        for ($i = 0; $i < $jumlahItemKeranjang; $i++) {
            $idx = $keranjangIndexBarang[$i];
            echo sprintf(
                "%-4d%-26s%-8d%7s%-7d%7s%-11d\n",
                $i + 1,
                $namaBarang[$idx],
                $keranjangQty[$i],
                "Rp ",
                $hargaBarang[$idx],
                "Rp ",
                $keranjangSubtotal[$i]
            );
        }

        cetakGarisPemisah('-', 75);
        echo sprintf("%-38s: Rp %d\n", "Total Tagihan Akhir", $totalTagihanAkhir);
        echo sprintf("%-38s: Rp %d\n", "Uang Pembayaran Tunai", $uangBayar);
        echo sprintf("%-38s: Rp %d\n", "Uang Kembalian", $uangKembalian);
        cetakGarisPemisah('=', 75);
        echo "\n";

        // Akumulasi Statistik Shift Kasir
        $totalPelangganShift++;
        $totalOmsetShift += $totalTagihanAkhir;

        // Konfirmasi Pelanggan Berikutnya
        echo "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ";
        $lanjutSesi = bacaAngka();
        if ($lanjutSesi === null) {
            exit(1);
        }

        while ($lanjutSesi !== 1 && $lanjutSesi !== 0) {
            echo "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 (Ya) atau 0 (Tutup Kasir) : ";
            $lanjutSesi = bacaAngka();
            if ($lanjutSesi === null) {
                exit(1);
            }
        }
        echo "\n";
    } while ($lanjutSesi === 1);

    // ====================================================================
    // 3. REKAPITULASI PENJUALAN HARIAN KASIR (TUTUP SHIFT)
    // ====================================================================
    cetakGarisPemisah('=', 75);
    echo "                LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR\n";
    echo "                            WARUNG MAKMUR JAYA\n";
    echo "                       Penanggung Jawab : {$namaKasir}\n";
    echo "                       Waktu Penutupan  : {$waktuTransaksi}\n";
    cetakGarisPemisah('=', 75);
    echo sprintf("%-28s: %d Transaksi\n", "Jumlah Pelanggan Dilayani", $totalPelangganShift);
    echo sprintf("%-28s: Rp %d\n", "Total Omset Penjualan", $totalOmsetShift);
    echo sprintf("%-28s: SHIFT SELESAI (KASIR RESMI DITUTUP)\n", "Status Operasional Kasir");
    cetakGarisPemisah('=', 75);

    // Panggil Prosedur Footer dengan argumen aktual identitas Aturan 12
    tampilkanFooterProgram(
        $namaPengembang,
        $namaMahasiswa,
        $npmMahasiswa,
        $kelasMahasiswa,
        $versiProgram
    );
}

main();

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai]
 *      -> [Inisialisasi Identitas Aturan 12 & 4 Array Master Paralel]
 *      -> [Panggil tampilkanHeaderProgram(...)]
 *      -> [do { Reset Array Keranjang -> Panggil tampilkanEtalase(...)
 *               -> Loop Input Item & Menu Guarding -> Kalkulasi Total
 *               -> Validasi Pembayaran Tunai -> Cetak Nota Struk
 *               -> Akumulasi Shift -> Cek $lanjutSesi === 1 }]
 *      -> [Cetak Laporan Rekapitulasi Shift Harian]
 *      -> [Panggil tampilkanFooterProgram(...)]
 *    [Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & MEKANISME MEMORI PHP (ATURAN 21):
 *    - STDIN & fgets() : Pada PHP CLI, konstanta 'STDIN' sudah otomatis terbuka
 *                        tanpa perlu 'include'. Fungsi 'fgets(STDIN)' membaca
 *                        satu baris penuh beserta newline-nya, dan mengembalikan
 *                        'false' jika input ditutup (EOF) sehingga kita dapat
 *                        berhenti bersih memakai 'exit(1)'.
 *    - sprintf()       : Menggunakan format specifier seperti '%-26s' (rata kiri
 *                        26 karakter) dan '%15s' (rata kanan 15 karakter).
 *                        Berbeda dengan manipulator 'left'/'right' di C++ yang
 *                        bersifat persisten pada 'cout', 'sprintf()' tidak
 *                        mengubah state stream global sehingga antar tabel aman.
 *    - Array Passing   : Array di PHP dilewatkan dengan mekanisme Copy-on-Write
 *                        (hemat memori selama hanya dibaca) dan membawa panjang
 *                        datanya sendiri via 'count()', berbeda dengan array decay
 *                        di C++ yang mewajibkan parameter ukuran terpisah.
 *    - Strict Type Hint: PHP 8.4 mendukung type hint pada parameter fungsi
 *                        ('string', 'int', 'array', '?int', 'void') sehingga
 *                        tanda tangan prosedur tetap jelas seperti C++.
 *
 * 3. TRANSISI MENUJU PEMROGRAMAN BERORIENTASI OBJEK (PBO - SERI 3a):
 *    - Saat ini 4 atribut produk masih terpisah menjadi 4 array paralel
 *      ($kodeBarang, $namaBarang, $kategoriBarang, $hargaBarang) dan prosedur
 *      'tampilkanEtalase()' harus menerima keempat argumen tersebut.
 *    - Pada paradigma OOP nanti (Seri 3a), data dan fungsi independen tersebut
 *      akan dibungkus menjadi Property dan Method di dalam cetakan objek.
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa menulis tanda '$' di depan nama variabel (contoh menulis 'kodeBarang'
 *      alih-alih '$kodeBarang'), yang dianggap PHP sebagai konstanta tak terdefinisi.
 *    - Memakai tanda '+' untuk menggabungkan string: di PHP, penyambungan teks
 *      memakai operator titik ('.'), bukan '+'! Operator '+' memaksa konversi angka.
 *    - Memakai '==' saat membandingkan 'null' atau '0' tanpa strict equality
 *      ('==='): di PHP lama, '"" == 0' atau 'null == 0' bisa menjebak logika.
 *    - Lupa mereset array keranjang dan '$jumlahItemKeranjang = 0' di awal sesi
 *      'do-while', menyebabkan item pelanggan ke-1 terbawa ke pelanggan ke-2.
 * ============================================================================
 */
