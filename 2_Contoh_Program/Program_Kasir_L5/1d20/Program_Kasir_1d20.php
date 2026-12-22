<?php
/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d20 (Perulangan Dinamis Kondisi Awal 'while' Loop) - Edisi PHP
 * Bahasa       : PHP 8.4 CLI (Backend Enterprise & Web POS Application)
 * Target UI    : Laravel / MVC Native (Aplikasi Kasir Web & Point of Sales)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1d20:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari perulangan
 * terhitung statis ('for' loop di Versi 1d10) menuju PERULANGAN KONDISIONAL
 * EVALUASI AWAL (Pre-Test Conditional Loop) menggunakan perintah 'while':
 * 1. Pengisian keranjang belanja dinamis berbasis konfirmasi 'Y/T' sehingga
 *    kasir tidak lagi dibatasi jumlah slot kaku per transaksi.
 * 2. Validasi kuantitas pembelian ('while ($qtyInput <= 0)') agar kasir tidak
 *    lolos menginput angka nol atau negatif.
 * 3. Validasi pembayaran tunai bertingkat ('while ($uangBayar < $totalTagihanAkhir)')
 *    untuk mencegah transaksi selesai dengan kembalian minus saat uang kurang.
 * 4. Evaluasi diskon belanja 5% otomatis jika total kotor >= Rp 100.000.
 * 5. Menampilkan identitas template Aturan 12 pada Header & Footer terminal.
 *
 * PEDAGOGICAL DESIGN: MENGAPA BERALIH KE 'while' LOOP?
 * - 'for' loop cocok ketika jumlah putaran PASTI sejak awal (misal mencetak 4
 *   barang di etalase).
 * - 'while' loop wajib dipakai saat jumlah putaran TIDAK BISA DITEBAK di awal,
 *   seperti berapa kali pelanggan merogoh dompet untuk menambah uang yang kurang
 *   atau berapa jenis barang yang ingin dibeli sebelum menekan 'T'.
 *
 * JEMBATAN PEMAHAMAN C++ KE PHP (ATURAN 13 - KOMPARASI SINTAKS):
 * 1. Perintah Output (I/O):
 *    Perintah 'echo' dan 'printf()' di PHP adalah padanan langsung dari
 *    'cout <<' dan manipulator '<iomanip>' ('setw', 'left') di C++.
 *    Format specifier '%-25s' di 'printf()' menghasilkan kolom rata kiri
 *    selebar 25 karakter, tanpa meninggalkan efek sticky di stream seperti C++.
 * 2. Perintah Input & Penanganan Error:
 *    Di PHP CLI, pembacaan keyboard memakai 'fgets(STDIN)' (setara 'cin >>'
 *    di C++, tetapi membaca satu baris penuh). Untuk validasi angka bulat ketat
 *    dipakai 'filter_var(..., FILTER_VALIDATE_INT)' sebagai pengganti pengecekan
 *    status gagal 'cin' dan 'cin.clear()' di C++.
 * 3. Tipe Data & Struktur Program:
 *    PHP bersifat dynamically typed dan setiap variabel wajib diawali tanda '$'.
 *    Sama seperti C++, di Versi 1d20 ini logika ditulis secara PROSEDURAL
 *    murni di dalam fungsi 'main()' (BELUM membungkus data ke Class OOP).
 *
 * NAMING CONVENTIONS (PHP-FIG PSR-1 & PSR-12) & ATURAN 12:
 * - Berdasarkan standar PHP-FIG PSR-1 & PSR-12:
 *   1. Variabel lokal dan fungsi memakai 'camelCase'
 *      (contoh: $jumlahItemTerpilih, $totalBelanjaKotor, $uangBayar).
 *   2. Konstanta memakai 'UPPER_SNAKE_CASE' (JUMLAH_BARANG, MAX_KERANJANG).
 * - Lima variabel identitas template Aturan 12 ($namaPengembang,
 *   $namaMahasiswa, $npmMahasiswa, $kelasMahasiswa, $versiProgram) sudah
 *   otomatis selaras dengan gaya 'camelCase' pada PSR-12.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat sebagian dari tugas mahasiswa:
 * - Memuat tepat 4 barang master acak gabungan ganjil & genap (BRG03, BRG08,
 *   BRG01, BRG14) dalam urutan non-sekuensial.
 * - Atribut stok gudang dan ukuran kemasan SENGAJA DIHILANGKAN agar mahasiswa
 *   melengkapinya secara mandiri pada tugas praktikum.
 * - Paradigma masih prosedural murni di dalam 'main()' tanpa Class OOP.
 * ============================================================================
 */

function main(): void
{
    // ========================================================================
    // 1. IDENTITAS TEMPLATE WATERMARKING (ATURAN 12)
    // ========================================================================
    // Template identitas Aturan 12: isi variabel ini dengan biodata masing-masing.
    $namaPengembang = "Rakhmat Dedi G";
    $namaMahasiswa  = "Budi Santoso";
    $npmMahasiswa   = "22081010099";
    $kelasMahasiswa = "IF-26-PBO";
    $versiProgram   = "Versi 1d20";

    // ========================================================================
    // 2. MASTER DATA INVENTARIS TOKO (CONTOH DOSEN: 4 BARANG ACAK)
    // ========================================================================
    // Gabungan acak nomor urut ganjil & genap dari 20 master inventaris:
    // BRG03 (No. 3), BRG08 (No. 8), BRG01 (No. 1), BRG14 (No. 14).
    $JUMLAH_BARANG = 4;

    // Matriks Array 2D untuk data teks: [Kode SKU, Nama Produk, Kategori]
    $katalogBarang = [
        ["BRG03", "Minyak Goreng Sawit", "Sembako"],
        ["BRG08", "Susu Kental Manis", "Minuman"],
        ["BRG01", "Beras Ramos", "Sembako"],
        ["BRG14", "Deterjen Bubuk Bersih", "Rumah Tangga"],
    ];

    // Array 1D paralel untuk harga satuan barang (dalam Rupiah)
    $hargaBarang = [
        35000, // Harga BRG03 - Minyak Goreng Sawit
        12500, // Harga BRG08 - Susu Kental Manis
        75000, // Harga BRG01 - Beras Ramos
        19500, // Harga BRG14 - Deterjen Bubuk Bersih
    ];

    // ========================================================================
    // 3. HEADER PROGRAM KASIR & WATERMARK IDENTITAS (ATURAN 12)
    // ========================================================================
    // Gunakan "\n" eksplisit agar End-Of-Line konsisten LF lintas OS (seperti '\n' di C++).
    echo "======================================================================\n";
    echo "WARUNG MAKMUR JAYA - SISTEM KASIR {$versiProgram}\n";
    echo "Praktikum Pemrograman Berorientasi Objek 2026/2027\n";
    echo "----------------------------------------------------------------------\n";
    echo "Pengembang : {$namaPengembang}\n";
    echo "Kelas      : {$kelasMahasiswa}\n";
    echo "NPM        : {$npmMahasiswa}\n";
    echo "Nama       : {$namaMahasiswa}\n";
    echo "======================================================================\n\n";

    // ========================================================================
    // 4. MENAMPILKAN ETALASE PRODUK OTOMATIS VIA 'for' LOOP
    // ========================================================================
    // 'for' tetap ideal di sini karena jumlah master etalase sudah pasti = 4.
    echo "DAFTAR PRODUK PILIHAN DI ETALASE:\n";
    echo "----------------------------------------------------------------------\n";
    // printf(): padanan format kolom setw() + left pada <iomanip> C++
    printf("%-4s%-8s%-25s%-15s%s\n", "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan");
    echo "----------------------------------------------------------------------\n";

    for ($i = 0; $i < $JUMLAH_BARANG; $i++) {
        printf(
            "%-4d%-8s%-25s%-15sRp %d\n",
            ($i + 1),
            $katalogBarang[$i][0],
            $katalogBarang[$i][1],
            $katalogBarang[$i][2],
            $hargaBarang[$i]
        );
    }
    echo "----------------------------------------------------------------------\n";
    echo "[Info]: {$JUMLAH_BARANG} Produk berhasil dimuat ke etalase secara otomatis.\n\n";

    // ========================================================================
    // 5. PENGISIAN KERANJANG BELANJA DINAMIS VIA 'while' LOOP (KONFIRMASI Y/T)
    // ========================================================================
    // Ibarat troli belanja berkapasitas 10 slot: pelanggan bebas berhenti
    // kapan saja setelah item ke-1, ke-2, dst. dengan menekan 'T'.
    $MAX_KERANJANG = 10;
    $keranjangPilihan = []; // Menyimpan indeks barang (0..JUMLAH_BARANG-1)
    $keranjangQty     = []; // Menyimpan kuantitas beli per item
    $subtotalItem     = []; // Menyimpan subtotal harga per item

    $jumlahItemTerpilih = 0;
    $tambahLagi = "Y";

    echo "--- INPUT TRANSAKSI KERANJANG BELANJA ---\n";
    while (($tambahLagi === "Y" || $tambahLagi === "y") && ($jumlahItemTerpilih < $MAX_KERANJANG)) {
        echo "Pilih Nomor Barang di Etalase (1-{$JUMLAH_BARANG}) : ";

        // fgets(STDIN) mengembalikan false jika mencapai EOF (End-Of-File)
        $rawPilihan = fgets(STDIN);
        if ($rawPilihan === false) {
            echo "\n[Info]: Input berakhir (EOF). Pengisian keranjang dihentikan.\n";
            break;
        }

        // filter_var(..., FILTER_VALIDATE_INT) memvalidasi angka bulat secara ketat
        $nomorPilihan = filter_var(trim($rawPilihan), FILTER_VALIDATE_INT);
        if ($nomorPilihan === false) {
            echo "[Peringatan]: Pilihan harus berupa angka! Silakan ulangi.\n";
            continue;
        }

        // Cek apakah nomor barang berada pada rentang etalase yang sah
        if ($nomorPilihan >= 1 && $nomorPilihan <= $JUMLAH_BARANG) {
            $idx = $nomorPilihan - 1; // Konversi 1-based user input ke 0-based index array

            // Validasi Kuantitas Positif via 'while' (Sanity Check)
            // Kondisi diuji di awal: selama $qtyInput <= 0, kasir dikunci untuk input ulang
            $qtyInput = 0;
            while ($qtyInput <= 0) {
                echo "Jumlah Beli " . $katalogBarang[$idx][1] . " : ";
                $rawQty = fgets(STDIN);
                if ($rawQty === false) {
                    echo "\n[Info]: Input berakhir (EOF). Transaksi dihentikan.\n";
                    exit(1); // Keluar dengan kode 1 (setara 'return 1;' di C++)
                }

                $parsedQty = filter_var(trim($rawQty), FILTER_VALIDATE_INT);
                if ($parsedQty === false) {
                    $qtyInput = 0;
                    echo "[Peringatan]: Kuantitas harus berupa angka bulat positif!\n";
                    continue;
                }

                $qtyInput = $parsedQty;
                if ($qtyInput <= 0) {
                    echo "[Peringatan]: Kuantitas harus minimal 1!\n";
                }
            }

            // Simpan transaksi item yang valid ke slot aktif keranjang
            $keranjangPilihan[$jumlahItemTerpilih] = $idx;
            $keranjangQty[$jumlahItemTerpilih] = $qtyInput;
            $jumlahItemTerpilih++;

            // Tanya konfirmasi tambah barang jika kapasitas buffer masih tersedia
            if ($jumlahItemTerpilih < $MAX_KERANJANG) {
                echo "Tambah barang belanjaan lagi? (Y/T) : ";
                while (true) {
                    $rawTambah = fgets(STDIN);
                    if ($rawTambah === false) {
                        echo "\n[Info]: Input berakhir (EOF). Lanjut ke pembayaran.\n";
                        $tambahLagi = "T";
                        break;
                    }
                    $teksTambah = trim($rawTambah);
                    if ($teksTambah !== "") {
                        $tambahLagi = $teksTambah[0];
                        break;
                    }
                }
                echo "\n";
            } else {
                echo "[Info]: Keranjang belanja telah mencapai batas maksimum ({$MAX_KERANJANG} item)!\n";
                $tambahLagi = "T";
            }
        } else {
            echo "[Peringatan]: Nomor barang di luar daftar etalase! Silakan ulangi.\n";
        }
    }

    // Pengaman apabila program berakhir sebelum ada 1 item pun yang masuk
    if ($jumlahItemTerpilih === 0) {
        echo "[Info]: Tidak ada barang di keranjang. Transaksi dibatalkan.\n";
        echo "======================================================================\n";
        echo "PROGRAM TRANSAKSI SELESAI ({$versiProgram})\n";
        echo "Pengembang     : {$namaPengembang}\n";
        echo "Kasir Bertugas : {$namaMahasiswa} ({$npmMahasiswa}) - Kelas: {$kelasMahasiswa}\n";
        echo "======================================================================\n";
        return;
    }

    echo "[Info]: Pengisian keranjang belanja selesai. Total {$jumlahItemTerpilih} jenis barang dipilih.\n\n";

    // ========================================================================
    // 6. KALKULASI SUBTOTAL, AKUMULASI KOTOR, & DISKON BELANJA (5% >= 100.000)
    // ========================================================================
    $totalBelanjaKotor = 0; // Accumulator variable untuk menjumlahkan seluruh subtotal
    for ($j = 0; $j < $jumlahItemTerpilih; $j++) {
        $idx = $keranjangPilihan[$j];
        $subtotalItem[$j] = $hargaBarang[$idx] * $keranjangQty[$j];
        $totalBelanjaKotor += $subtotalItem[$j];
    }

    // Evaluasi diskon baseline dosen: 5% jika total belanja kotor >= Rp 100.000
    $diskonBelanja = 0;
    if ($totalBelanjaKotor >= 100000) {
        $diskonBelanja = (int)($totalBelanjaKotor * 0.05 + 0.5); // Pembulatan aman ke integer
    }
    $totalTagihanAkhir = $totalBelanjaKotor - $diskonBelanja;

    // ========================================================================
    // 7. VALIDASI PEMBAYARAN TUNAI VIA 'while' LOOP (ANTI-KEMBALIAN MINUS)
    // ========================================================================
    echo "======================================================================\n";
    echo "Total Tagihan Kotor   : Rp {$totalBelanjaKotor}\n";
    echo "Potongan Diskon (5%)  : Rp {$diskonBelanja}\n";
    echo "Total Tagihan Akhir   : Rp {$totalTagihanAkhir}\n";
    echo "======================================================================\n";

    $uangBayar = 0;
    $inputBayarValid = false;
    while (!$inputBayarValid) {
        echo "Masukkan Uang Tunai   : Rp ";
        $rawBayar = fgets(STDIN);
        if ($rawBayar === false) {
            echo "\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.\n";
            exit(1);
        }

        $parsedBayar = filter_var(trim($rawBayar), FILTER_VALIDATE_INT);
        if ($parsedBayar !== false) {
            $uangBayar = $parsedBayar;
            $inputBayarValid = true;
        } else {
            echo "[Peringatan]: Nominal uang tunai harus berupa angka!\n";
        }
    }

    // Selama uang tunai masih kurang dari total tagihan, tolak penyelesaian & tagih ulang
    while ($uangBayar < $totalTagihanAkhir) {
        $kekurangan = $totalTagihanAkhir - $uangBayar;
        echo "[Peringatan]: Uang pembayaran kurang Rp {$kekurangan}! Total tagihan: Rp {$totalTagihanAkhir}.\n";
        echo "Silakan masukkan nominal uang yang mencukupi: Rp ";

        $rawUlang = fgets(STDIN);
        if ($rawUlang === false) {
            echo "\n[Peringatan]: Input pembayaran terputus (EOF). Transaksi dibatalkan.\n";
            exit(1);
        }

        $parsedUlang = filter_var(trim($rawUlang), FILTER_VALIDATE_INT);
        if ($parsedUlang === false) {
            $uangBayar = 0;
            echo "[Peringatan]: Nominal uang tunai harus berupa angka!\n";
        } else {
            $uangBayar = $parsedUlang;
        }
    }

    $uangKembalian = $uangBayar - $totalTagihanAkhir;
    echo "\n";

    // ========================================================================
    // 8. PENCETAKAN STRUK PEMBELIAN KONSUMEN VIA 'for' LOOP
    // ========================================================================
    echo "======================================================================\n";
    echo "                     STRUK PEMBELIAN KONSUMEN\n";
    echo "                       WARUNG MAKMUR JAYA\n";
    echo "                    Kasir : {$namaPengembang}\n";
    echo "======================================================================\n";
    printf("%-4s%-25s%-15s%-6s%s\n", "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal");
    echo "----------------------------------------------------------------------\n";

    for ($j = 0; $j < $jumlahItemTerpilih; $j++) {
        $idx = $keranjangPilihan[$j];
        printf(
            "%-4d%-25sRp %-12d%-6dRp %d\n",
            ($j + 1),
            $katalogBarang[$idx][1],
            $hargaBarang[$idx],
            $keranjangQty[$j],
            $subtotalItem[$j]
        );
    }

    echo "----------------------------------------------------------------------\n";
    printf("%-29s: Rp %d\n", "Total Belanja Kotor", $totalBelanjaKotor);
    printf("%-29s: Rp %d\n", "Diskon Belanja (5%)", $diskonBelanja);
    printf("%-29s: Rp %d\n", "Total Tagihan Akhir", $totalTagihanAkhir);
    echo "----------------------------------------------------------------------\n";
    printf("%-29s: Rp %d\n", "Uang Tunai Diserahkan", $uangBayar);
    printf("%-29s: Rp %d\n", "Uang Kembalian", $uangKembalian);
    echo "======================================================================\n\n";

    // ========================================================================
    // 9. FOOTER PROGRAM & WATERMARK IDENTITAS (ATURAN 12)
    // ========================================================================
    echo "======================================================================\n";
    echo "PROGRAM TRANSAKSI SELESAI ({$versiProgram})\n";
    echo "Terima kasih telah berbelanja di Warung Makmur Jaya!\n";
    echo "Pengembang     : {$namaPengembang}\n";
    echo "Kasir Bertugas : {$namaMahasiswa} ({$npmMahasiswa}) - Kelas: {$kelasMahasiswa}\n";
    echo "======================================================================\n";
}

// Memanggil fungsi prosedural main() sebagai titik masuk eksekusi CLI
main();

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (VERSI 1d20):
 *    [Inisialisasi Identitas & 4 Master Produk]
 *      -> [Cetak Header & Etalase via 'for']
 *      -> [Loop Keranjang 'while' (konfirmasi Y/T & kapasitas buffer)]
 *           |-- [Validasi Nomor Barang 1..4]
 *           '-- [Loop Validasi Kuantitas 'while ($qtyInput <= 0)']
 *      -> [Hitung Subtotal, Total Kotor, & Diskon 5% (>= Rp 100.000)]
 *      -> [Loop Validasi Pembayaran 'while ($uangBayar < $totalTagihanAkhir)']
 *      -> [Cetak Struk Belanja via 'for' (sebanyak $jumlahItemTerpilih)]
 *      -> [Cetak Footer Identitas & Selesai]
 *
 * 2. DEEP-DIVE PUSTAKA & FITUR BARU VERSI 1d20 (ATURAN 21):
 *    - 'filter_var($str, FILTER_VALIDATE_INT)' (Baru diperkenalkan di 1d20):
 *      Di PHP, casting paksa '(int)"abc"' akan diam-diam menghasilkan angka 0
 *      tanpa pesan error! Jika dipakai langsung, input huruf "abc" akan
 *      dianggap angka 0. Fungsi 'filter_var()' dengan konstanta
 *      'FILTER_VALIDATE_INT' memastikan hanya teks bilangan bulat murni yang
 *      diterima, sedangkan teks tak valid mengembalikan boolean 'false'.
 *    - Operator Identik '===' vs '==' pada 'filter_var()' & 'fgets(STDIN)':
 *      Angka 0 yang sah bersifat "falsy" di PHP. Jika kita mengecek
 *      'if (!$parsedQty)', angka 0 akan disalahartikan sebagai gagal parsing!
 *      Operator identitas ketat '===' memeriksa nilai SEKALIGUS tipe data
 *      sehingga '0 === false' bernilai salah, sedangkan 'false === false' benar.
 *    - 'exit(1)' pada CLI (Command Line Interface):
 *      Sama seperti 'return 1;' pada fungsi 'main()' di C++, 'exit(1);'
 *      menghentikan eksekusi skrip PHP seketika sambil mengirim status kode
 *      non-zero (1) ke sistem operasi bila stream input terputus (EOF).
 *    - Perbedaan Terminologi Prosedural vs PBO (Aturan 13):
 *      Di Versi 1d20 ini, seluruh data masih berupa variabel dan array
 *      independen di dalam fungsi prosedural 'main()'. Nantinya di Versi 3a,
 *      variabel berubah istilah menjadi Property/Atribut dan fungsi menjadi
 *      Method di dalam sebuah Class.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Memanggil 'trim(fgets(STDIN))' langsung tanpa mengecek '=== false':
 *      Di PHP 8.4, mengirim 'false' (saat EOF) ke fungsi 'trim()' memicu
 *      peringatan 'Deprecated' karena mengharapkan tipe string. Selalu tampung
 *      hasil 'fgets(STDIN)' dan cek '=== false' terlebih dahulu.
 *    - Lupa memakai tanda '$' di depan nama variabel PHP atau lupa titik koma ';'.
 *    - Memakai 'PHP_EOL' pada sistem operasi Windows saat membutuhkan format
 *      output LF ('\n') murni lintas platform—gunakan "\n" eksplisit agar
 *      konsisten dengan output C++ di pipeline pengujian.
 *    - Mengisi kondisi 'while ($uangBayar < $totalTagihanAkhir);' dengan titik
 *      koma di akhir baris yang membuat loop kosong berjalan tanpa henti.
 * ============================================================================
 */
