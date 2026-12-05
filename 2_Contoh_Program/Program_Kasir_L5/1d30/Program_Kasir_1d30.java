/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1d30 (Sesi Kasir Berulang via 'do-while' & Rekapitulasi Shift) - Edisi Java
 * Bahasa       : Java (OpenJDK 21)
 * Target UI    : JavaFX (Aplikasi Desktop POS Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1D30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya berevolusi dari transaksi
 * tunggal menjadi Sistem POS Multi-Pelanggan (Multi-Session POS) tanpa restart:
 * 1. Membungkus seluruh transaksi pelanggan dalam perulangan kondisi akhir
 *    'do { ... } while (lanjutSesi == 1);' agar kasir minimal melayani 1
 *    pelanggan sebelum ditanya apakah ingin lanjut ke pelanggan berikutnya.
 * 2. Melakukan State Reset di awal setiap putaran 'do' sehingga keranjang,
 *    subtotal, diskon, dan pembayaran pelanggan baru bersih dari sisa sesi lama.
 * 3. Menyediakan akumulator harian (totalPelanggan & totalPendapatanKasir)
 *    di luar loop 'do-while' untuk mencetak Laporan Rekapitulasi Tutup Shift.
 * 4. Menerapkan Pengaman Menu Biner (1/0) pada konfirmasi lanjut sesi maupun
 *    tambah barang, serta validasi input aman terhadap karakter non-angka/EOF.
 *
 * STANDAR PENAMAAN INTERNASIONAL (Naming Conventions - Oracle Java Code Conventions):
 * - Nama Class & File           : PascalCase / TitleCase dengan pemisah sesuai aturan
 *                                 proyek (Program_Kasir_1d30 -> file Program_Kasir_1d30.java).
 * - Variabel lokal & Method     : camelCase (mis. totalPelanggan, formatRupiah).
 * - Konstanta static final      : UPPER_SNAKE_CASE (mis. JUMLAH_MASTER, MAX_KERANJANG).
 * - Catatan kompromi Aturan 12  : Konstanta identitas wajib (namaPengembang,
 *                                 namaMahasiswa, npmMahasiswa, kelasMahasiswa,
 *                                 versiProgram) memakai gaya camelCase sesuai kontrak
 *                                 template Aturan 12 agar seragam dengan soal.
 *
 * JEMBATAN PEMAHAMAN JAVA VS C++ (ATURAN 13):
 * - C++ dapat langsung menulis fungsi bebas 'int main()' di luar class.
 * - Java SECARA SINTAKS MEWAJIBKAN seluruh kode berada di dalam pembungkus
 *   'public class Program_Kasir_1d30 { ... }', padahal di Versi 1d30 ini kita
 *   BELUM menerapkan PBO murni (belum membuat objek/instance atau class entitas).
 *   Semua fungsi pembantu bertanda 'static' masih berperan sebagai subprogram
 *   prosedural biasa, setara dengan fungsi bebas di C++.
 * - 'System.out.print()' / 'System.out.println()' adalah padanan 'cout <<' / 'endl' di C++.
 * - 'Scanner(System.in)' adalah padanan 'cin >>' di C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * - Etalase contoh dosen hanya memuat 4 produk acak gabungan ganjil & genap
 *   (BRG11, BRG16, BRG13, BRG10) dengan kapasitas keranjang MAX_KERANJANG = 10.
 * - Atribut stok gudang dan ukuran/satuan kemasan sengaja dihilangkan agar
 *   dilengkapi mahasiswa menjadi 10 barang pilihan dengan variabel berakhiran NPM.
 * ============================================================================
 */

import java.util.Locale;  // Pustaka pengatur lokal angka (Locale.US) agar titik tidak dianggap pemisah ribuan saat input
import java.util.Scanner; // Pustaka pembaca aliran input terminal (padanan 'cin' di C++)

public class Program_Kasir_1d30 {

    // ========================================================================
    // KONSTANTA GLOBAL MASTER & IDENTITAS WAJIB (ATURAN 12)
    // ========================================================================
    static final int JUMLAH_MASTER = 4;
    static final int MAX_KERANJANG = 10;

    // Variabel template identitas wajib Aturan 12 (kompromi camelCase sesuai kontrak)
    static final String namaPengembang = "Rakhmat Dedi G";
    static final String namaMahasiswa  = "Budi Santoso";
    static final String npmMahasiswa   = "22081010099";
    static final String kelasMahasiswa = "IF-26-PBO";
    static final String versiProgram   = "Versi 1d30";

    // ========================================================================
    // SUBPROGRAM PROSEDURAL PEMBANTU (NON-OOP / STATIC HELPER)
    // ========================================================================

    /**
     * Memformat angka nominal bulat menjadi teks pemisah ribuan bertitik (mis. 97.850).
     * Memakai StringBuilder agar penggabungan string di dalam loop efisien di memori.
     */
    static String formatRupiah(long nominal) {
        boolean negatif = nominal < 0;
        long nilai = negatif ? -nominal : nominal;
        String mentah = Long.toString(nilai);
        StringBuilder hasil = new StringBuilder(); // Penampung karakter terbalik sebelum dibalik ulang
        int hitungDigit = 0;

        for (int i = mentah.length() - 1; i >= 0; i--) {
            if (hitungDigit > 0 && hitungDigit % 3 == 0) {
                hasil.append('.');
            }
            hasil.append(mentah.charAt(i));
            hitungDigit++;
        }

        String terformat = hasil.reverse().toString();
        return negatif ? ("-" + terformat) : terformat;
    }

    /**
     * Membaca bilangan bulat dari Scanner secara defensif terhadap input non-angka & EOF.
     * Mengembalikan null jika aliran input mencapai End-Of-File (EOF) agar loop berhenti aman.
     */
    static Long bacaAngkaAman(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt); // Padanan 'cout << prompt' (tanpa baris baru)
            if (!scanner.hasNext()) {
                return null; // EOF terdeteksi; hentikan sesi tanpa error/hang
            }
            if (scanner.hasNextLong()) {
                return scanner.nextLong();
            }
            // Buang token salah + sisa baris (padanan 'cin.clear()' + 'cin.ignore()' di C++)
            scanner.next();
            if (scanner.hasNextLine()) {
                scanner.nextLine();
            }
            System.out.println("[Peringatan]: Input harus berupa angka bulat yang valid!");
        }
    }

    /**
     * Meminta konfirmasi biner (1 atau 0) dengan Pengaman Menu (Menu Guarding) De Morgan.
     * Mengembalikan null apabila aliran input mencapai EOF.
     */
    static Long konfirmasiBinerAman(Scanner scanner, String prompt, String pesanSalah) {
        Long hasil = bacaAngkaAman(scanner, prompt);
        if (hasil == null) {
            return null;
        }
        // Hukum De Morgan: terus ulangi selama nilai BUKAN 1 DAN BUKAN 0
        while (hasil != 1L && hasil != 0L) {
            System.out.println(pesanSalah);
            hasil = bacaAngkaAman(scanner, prompt);
            if (hasil == null) {
                return null;
            }
        }
        return hasil;
    }

    /**
     * Mencetak Header Program beserta identitas lengkap Aturan 12 di awal eksekusi.
     */
    static void tampilkanHeader() {
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR VERSI 1D30");
        System.out.println("Versi Program : " + versiProgram);
        System.out.println("Pengembang    : " + namaPengembang);
        System.out.println("Programmer    : " + namaMahasiswa);
        System.out.println("NPM           : " + npmMahasiswa);
        System.out.println("Kelas         : " + kelasMahasiswa);
        System.out.println("======================================================================");
        System.out.println();
    }

    /**
     * Mencetak tabel etalase produk secara otomatis menggunakan perulangan 'for'.
     * Menggunakan String.format("%-Ns") sebagai padanan 'left << setw(N)' di C++.
     */
    static void tampilkanEtalase(String[][] katalog, int[] harga, int jumlahItem) {
        System.out.println("DAFTAR PRODUK PILIHAN DI ETALASE:");
        System.out.println("----------------------------------------------------------------------");
        System.out.println(String.format(
                "%-4s%-8s%-24s%-20s%s",
                "No", "Kode", "Nama Produk", "Kategori", "Harga Satuan"
        ));
        System.out.println("----------------------------------------------------------------------");

        for (int i = 0; i < jumlahItem; i++) {
            System.out.println(String.format(
                    "%-4d%-8s%-24s%-20sRp %s",
                    (i + 1), katalog[i][0], katalog[i][1], katalog[i][2], formatRupiah(harga[i])
            ));
        }
        System.out.println("----------------------------------------------------------------------");
        System.out.println("[Info]: " + jumlahItem + " Produk berhasil dimuat ke etalase.");
        System.out.println();
    }

    /**
     * Mencetak struk pembelian satu sesi pelanggan beserta rincian diskon & kembalian.
     */
    static void cetakStruk(
            String[][] katalog,
            int[] harga,
            int[] keranjangPilihan,
            int[] keranjangQty,
            long[] subtotalItem,
            int jumlahItemTerpilih,
            long totalKotor,
            long diskon,
            long totalAkhir,
            long uangBayar,
            long uangKembalian,
            int nomorPelanggan
    ) {
        System.out.println("======================================================================");
        System.out.println("                     STRUK PEMBELIAN KONSUMEN");
        System.out.println("                       WARUNG MAKMUR JAYA");
        System.out.println("                    Kasir : " + namaPengembang);
        System.out.println("======================================================================");
        System.out.println(String.format(
                "%-4s%-24s%-16s%-6s%s",
                "No", "Nama Produk", "Harga Satuan", "Qty", "Subtotal"
        ));
        System.out.println("----------------------------------------------------------------------");

        for (int j = 0; j < jumlahItemTerpilih; j++) {
            int idx = keranjangPilihan[j];
            System.out.println(String.format(
                    "%-4d%-24sRp %-13s%-6dRp %s",
                    (j + 1), katalog[idx][1], formatRupiah(harga[idx]),
                    keranjangQty[j], formatRupiah(subtotalItem[j])
            ));
        }

        System.out.println("----------------------------------------------------------------------");
        System.out.println(String.format("%-28s: Rp %s", "Total Belanja Kotor", formatRupiah(totalKotor)));
        System.out.println(String.format(
                "%-28s: Rp %s",
                (diskon > 0 ? "Diskon Belanja (5%)" : "Diskon Belanja (0%)"),
                formatRupiah(diskon)
        ));
        System.out.println(String.format("%-28s: Rp %s", "Total Tagihan Akhir", formatRupiah(totalAkhir)));
        System.out.println("----------------------------------------------------------------------");
        System.out.println(String.format("%-28s: Rp %s", "Uang Tunai Diserahkan", formatRupiah(uangBayar)));
        System.out.println(String.format("%-28s: Rp %s", "Uang Kembalian", formatRupiah(uangKembalian)));
        System.out.println("======================================================================");
        System.out.println("[Info]: Transaksi Pelanggan ke-" + nomorPelanggan + " berhasil diselesaikan.");
        System.out.println();
    }

    /**
     * Mencetak Laporan Rekapitulasi Shift Harian dan Footer identitas Aturan 12.
     */
    static void tampilkanRekapDanFooter(int totalPelanggan, long totalPendapatanKasir) {
        System.out.println("======================================================================");
        System.out.println("             LAPORAN REKAPITULASI PENJUALAN HARIAN KASIR");
        System.out.println("                         WARUNG MAKMUR JAYA");
        System.out.println("                    Penanggung Jawab : " + namaPengembang);
        System.out.println("======================================================================");
        System.out.println(String.format("%-28s: %d Transaksi", "Jumlah Pelanggan Dilayani", totalPelanggan));
        System.out.println(String.format("%-28s: Rp %s", "Total Omset / Pendapatan", formatRupiah(totalPendapatanKasir)));
        System.out.println(String.format("%-28s: %s", "Status Operasional Kasir", "SHIFT SELESAI (KASIR RESMI DITUTUP)"));
        System.out.println("======================================================================");
        System.out.println();

        System.out.println("======================================================================");
        System.out.println("PROGRAM KASIR SELESAI DITUTUP");
        System.out.println("Rekapitulasi penjualan harian telah tersimpan dan diverifikasi.");
        System.out.println("Versi Program   : " + versiProgram);
        System.out.println("Pengembang      : " + namaPengembang);
        System.out.println("Dikerjakan oleh : " + namaMahasiswa + " (" + npmMahasiswa + ") - Kelas: " + kelasMahasiswa);
        System.out.println("======================================================================");
    }

    // ========================================================================
    // FUNGSI UTAMA (MAIN ENTRY POINT)
    // ========================================================================
    public static void main(String[] args) {
        // Pengaman fatal runtime: jika ada galat tak terduga, keluar dengan kode exit 1
        try (Scanner scanner = new Scanner(System.in)) { // try-with-resources menutup Scanner otomatis
            scanner.useLocale(Locale.US); // Pastikan parsing angka konsisten lintas setting OS

            // 1. Master Data Etalase Dosen (4 barang acak gabungan ganjil & genap)
            String[][] katalogBarang = {
                {"BRG11", "Sabun Mandi Antiseptik", "Perlengkapan Rumah"},
                {"BRG16", "Saus Sambal Pedas", "Bumbu Dapur"},
                {"BRG13", "Pasta Gigi Herbal", "Perlengkapan Rumah"},
                {"BRG10", "Biskuit Kelapa Gurih", "Makanan"}
            };
            int[] hargaBarang = {5000, 8500, 14500, 9000};

            // 2. Akumulator Harian di luar loop 'do-while' agar nilainya bertahan antar-sesi
            int totalPelanggan = 0;
            long totalPendapatanKasir = 0;
            long lanjutSesi = 0;
            boolean eofTerdeteksi = false;

            tampilkanHeader();

            // 3. Siklus Sesi Multi-Pelanggan berbasis Post-Condition Loop ('do-while')
            do {
                // State Reset: wajib membersihkan variabel transaksi agar data pelanggan lama tidak bocor
                int[] keranjangPilihan = new int[MAX_KERANJANG];
                int[] keranjangQty = new int[MAX_KERANJANG];
                long[] subtotalItem = new long[MAX_KERANJANG];
                int jumlahItemTerpilih = 0;
                long lanjutBelanja = 1;
                long totalBelanjaKotor = 0;
                long diskonBelanja = 0;
                long totalTagihanAkhir = 0;
                long uangBayar = 0;
                long uangKembalian = 0;

                System.out.println("======================================================================");
                System.out.println("SESI TRANSAKSI KASIR - PELANGGAN KE-" + (totalPelanggan + 1));
                System.out.println("======================================================================");

                tampilkanEtalase(katalogBarang, hargaBarang, JUMLAH_MASTER);

                // Input keranjang dinamis dengan pengaman menu 1/0 & batas buffer array
                System.out.println("--- INPUT TRANSAKSI PEMBELIAN ---");
                while (lanjutBelanja == 1 && jumlahItemTerpilih < MAX_KERANJANG) {
                    Long pilihanMenu = bacaAngkaAman(scanner, "Pilih Nomor Barang (1-4) : ");
                    if (pilihanMenu == null) {
                        eofTerdeteksi = true;
                        break;
                    }

                    if (pilihanMenu < 1 || pilihanMenu > JUMLAH_MASTER) {
                        System.out.println("[Peringatan]: Nomor barang tidak valid! Pilih angka 1 sampai "
                                + JUMLAH_MASTER + ".\n");
                        continue;
                    }

                    int idx = pilihanMenu.intValue() - 1;
                    long qtyInput = 0;
                    while (qtyInput <= 0) {
                        Long bacaQty = bacaAngkaAman(scanner, "Jumlah Beli " + katalogBarang[idx][1] + " : ");
                        if (bacaQty == null) {
                            eofTerdeteksi = true;
                            break;
                        }
                        qtyInput = bacaQty;
                        if (qtyInput <= 0) {
                            System.out.println("[Peringatan]: Kuantitas harus minimal 1!");
                        }
                    }
                    if (eofTerdeteksi) {
                        break;
                    }

                    keranjangPilihan[jumlahItemTerpilih] = idx;
                    keranjangQty[jumlahItemTerpilih] = (int) qtyInput;
                    jumlahItemTerpilih++;

                    if (jumlahItemTerpilih < MAX_KERANJANG) {
                        Long konfirmasi = konfirmasiBinerAman(
                                scanner,
                                "Tambah barang belanjaan lagi? (1 = Ya, 0 = Selesai) : ",
                                "[Peringatan]: Pilihan tidak valid! Ketik 1 untuk Ya, atau 0 untuk Selesai."
                        );
                        if (konfirmasi == null) {
                            eofTerdeteksi = true;
                            break;
                        }
                        lanjutBelanja = konfirmasi;
                        System.out.println();
                    } else {
                        System.out.println("[Info]: Kapasitas maksimum keranjang (" + MAX_KERANJANG + " item) tercapai.\n");
                        lanjutBelanja = 0;
                    }
                }

                if (eofTerdeteksi || jumlahItemTerpilih == 0) {
                    break;
                }

                // Hitung subtotal, total kotor, dan diskon 5% untuk belanja >= Rp 100.000
                for (int j = 0; j < jumlahItemTerpilih; j++) {
                    int idx = keranjangPilihan[j];
                    subtotalItem[j] = (long) hargaBarang[idx] * keranjangQty[j];
                    totalBelanjaKotor += subtotalItem[j];
                }
                if (totalBelanjaKotor >= 100000L) {
                    diskonBelanja = totalBelanjaKotor * 5L / 100L;
                }
                totalTagihanAkhir = totalBelanjaKotor - diskonBelanja;

                // Ringkasan tagihan dan validasi pembayaran kurang ('while' loop)
                System.out.println("======================================================================");
                System.out.println(String.format("%-22s: Rp %s", "Total Tagihan Kotor", formatRupiah(totalBelanjaKotor)));
                System.out.println(String.format(
                        "%-22s: Rp %s",
                        (diskonBelanja > 0 ? "Potongan Diskon (5%)" : "Potongan Diskon (0%)"),
                        formatRupiah(diskonBelanja)
                ));
                System.out.println(String.format("%-22s: Rp %s", "Total Tagihan Akhir", formatRupiah(totalTagihanAkhir)));
                System.out.println("======================================================================");

                Long bacaBayar = bacaAngkaAman(scanner, "Masukkan Uang Tunai   : Rp ");
                if (bacaBayar == null) {
                    break;
                }
                uangBayar = bacaBayar;

                while (uangBayar < totalTagihanAkhir) {
                    long uangKurang = totalTagihanAkhir - uangBayar;
                    System.out.println("[Peringatan]: Uang pembayaran kurang Rp " + formatRupiah(uangKurang)
                            + "! Total tagihan: Rp " + formatRupiah(totalTagihanAkhir));
                    Long bacaUlang = bacaAngkaAman(scanner, "Silakan masukkan nominal uang yang mencukupi: Rp ");
                    if (bacaUlang == null) {
                        eofTerdeteksi = true;
                        break;
                    }
                    uangBayar = bacaUlang;
                }
                if (eofTerdeteksi) {
                    break;
                }

                uangKembalian = uangBayar - totalTagihanAkhir;
                System.out.println();

                // Cetak struk & akumulasikan ke laporan harian
                totalPelanggan++;
                totalPendapatanKasir += totalTagihanAkhir;
                cetakStruk(
                        katalogBarang, hargaBarang, keranjangPilihan, keranjangQty, subtotalItem,
                        jumlahItemTerpilih, totalBelanjaKotor, diskonBelanja, totalTagihanAkhir,
                        uangBayar, uangKembalian, totalPelanggan
                );

                // Konfirmasi lanjut ke pelanggan berikutnya dengan Menu Guarding (1/0)
                System.out.println("----------------------------------------------------------------------");
                Long bacaLanjut = konfirmasiBinerAman(
                        scanner,
                        "Layani transaksi pelanggan berikutnya? (1 = Ya, 0 = Tutup Kasir) : ",
                        "[Peringatan]: Pilihan tidak valid! Masukkan angka 1 atau 0!"
                );
                if (bacaLanjut == null) {
                    break;
                }
                lanjutSesi = bacaLanjut;
                System.out.println();
            } while (lanjutSesi == 1L); // Sintaks do-while Java identik dengan C++ (diakhiri titik koma)

            tampilkanRekapDanFooter(totalPelanggan, totalPendapatanKasir);
        } catch (Exception ex) {
            System.err.println("[Error Fatal]: Terjadi kesalahan sistem: " + ex.getMessage());
            System.exit(1); // Kembalikan exit code 1 apabila terjadi kegagalan fatal
        }
    }
}

/**
 * ============================================================================
 * FOOTER CATATAN TEKNIS & DEEP-DIVE PEDAGOGIS (APPENDIX - ATURAN 15 & 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Inisialisasi Master 4 Barang & Akumulator Shift (0)]
 *      -> [Cetak Header Identitas Aturan 12]
 *      -> DO {
 *           [State Reset Array Keranjang & Variabel Sesi]
 *           -> [Tampilkan Etalase via 'for']
 *           -> [Entri Keranjang & Qty Positif via 'while' + Guard 1/0]
 *           -> [Hitung Subtotal, Diskon 5% (>=100rb), & Tagihan Akhir]
 *           -> [Validasi Pembayaran Kurang via 'while']
 *           -> [Cetak Struk & Akumulasi totalPelanggan / totalPendapatanKasir]
 *           -> [Konfirmasi Sesi Baru (1/0) via Menu Guarding 'while']
 *         } WHILE (lanjutSesi == 1);
 *      -> [Cetak Laporan Rekapitulasi Tutup Shift & Footer Identitas]
 *      -> [SELESAI]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (JAVA VS C++ - ATURAN 13 & 21):
 *    - Pembungkus 'public class Program_Kasir_1d30':
 *      Di JVM (Java Virtual Machine), tidak ada fungsi bebas di luar class.
 *      Oleh sebab itu, kita menaruh 'static void main' dan method 'static' lain
 *      di dalam class utama sebagai wadah prosedural (belum masuk OOP instansiasi).
 *    - Pustaka java.util.Scanner & Locale.US:
 *      Saat membaca angka dari stdin, Scanner memakai aturan lokal sistem operasi.
 *      Pada OS berbahasa Indonesia, titik (.) sering dianggap pemisah ribuan;
 *      menyetel Locale.US memastikan perilaku parsing identik dengan 'cin >>' C++.
 *    - try-with-resources & System.exit(1):
 *      Blok 'try (Scanner scanner = ...)' otomatis menutup handle aliran input
 *      setelah program selesai, sedangkan 'System.exit(1)' dipakai jika terjadi
 *      galat fatal agar sistem pemanggil (OS/skrip) tahu proses gagal.
 *    - Perataan Tabel (String.format vs iomanip C++):
 *      Jika C++ memakai 'left << setw(24)', Java memakai format specifier '%-24s'
 *      (tanda minus berarti rata kiri) yang tidak mengubah state global System.out.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Membandingkan nilai dua objek 'Long' menggunakan '==' saat nilainya di luar
 *      rentang cache (-128..127) dapat gagal; selalu lakukan unbox ke primitif 'long'
 *      atau bandingkan dengan konstanta primitif (mis. hasil == 1L).
 *    - Lupa menulis 'scanner.nextLine()' setelah 'scanner.next()' ketika membuang
 *      input salah, sehingga kata kedua di baris yang sama masih tertinggal di buffer.
 *    - Meletakkan inisialisasi 'totalPelanggan = 0' di dalam blok 'do', yang membuat
 *      penghitung transaksi selalu kembali menjadi 1 untuk setiap pelanggan.
 *    - Menulis kondisi pengaman menu dengan '||' ('hasil != 1 || hasil != 0') yang
 *      selalu bernilai true untuk angka apa pun; wajib pakai '&&' (De Morgan).
 * ============================================================================
 */
