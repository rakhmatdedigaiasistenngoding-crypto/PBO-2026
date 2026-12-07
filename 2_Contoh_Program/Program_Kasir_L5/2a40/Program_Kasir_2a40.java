/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2a40 (Manajemen Stok Dinamis di RAM, isStokCukup, & Clean Main) - Edisi Java
 * Bahasa       : Java (OpenJDK 21 - Paradigma Prosedural Modular dalam Wrapper Class)
 * Target UI    : JavaFX (Aplikasi Desktop Kasir POS Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2a40 (PENUTUP MODUL SERI 2A):
 * Versi 2a40 menyempurnakan arsitektur Clean Main dari Versi 2a30 dengan kontrol
 * stok dinamis di memori kerja (RAM) sebelum masuk ke File I/O (Seri 2b) dan OOP (Seri 3a):
 * 1. Manajemen Stok Dinamis di RAM (In-Memory State Mutation):
 *    Menambahkan array paralel `stokBarang[]` di RAM yang nilainya berkurang secara
 *    real-time setelah setiap transaksi dinyatakan lunas.
 * 2. Defensive Stock Guarding via Predikat `isStokCukup(...)`:
 *    Mencegah penjualan melebihi stok fisik di etalase (overselling prevention)
 *    sebelum barang masuk ke buffer keranjang belanja.
 * 3. Two-Phase Commit via `kurangiStokMaster(...)`:
 *    Validasi stok berjalan saat pilih item (check phase), sedangkan mutasi array
 *    stok master dieksekusi setelah pembayaran tunai lunas (commit phase).
 * 4. Audit Sisa Stok Akhir Shift:
 *    Prosedur `cetakLaporanRekapitulasi(...)` menampilkan sisa stok seluruh produk
 *    master sekaligus menandai item dengan stok kritis (<= 10 unit).
 * 5. Clean Main Architecture (<= 35 Baris):
 *    Method `main()` tetap ringkas sebagai konduktor alur tingkat tinggi.
 *
 * STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3 & 12):
 * - Oracle Java Code Conventions mewajibkan `PascalCase` untuk nama Class
 *   (`Program_Kasir_2a40`), `camelCase` untuk method & variabel lokal
 *   (`isStokCukup`, `layaniTransaksiPelanggan`), serta `UPPER_SNAKE_CASE` untuk
 *   konstanta `static final` (`BATAS_STOK_KRITIS`, `JUMLAH_MASTER`).
 * - Catatan Kompromi Aturan 12 vs 4.3: Lima konstanta template identitas
 *   (`namaPengembang`, `namaMahasiswa`, `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`)
 *   mempertahankan gaya `camelCase` agar konsisten lintas bahasa dan mudah diisi
 *   oleh mahasiswa.
 *
 * KOMPARASI SINTAKS DENGAN C++ (ATURAN 13):
 * - Pada C++, fungsi seperti `isStokCukup()` dan `main()` berdiri bebas di luar
 *   class. Di Java, aturan sintaks mewajibkan seluruh kode berada di dalam `public class`,
 *   NAMUN versi 2a40 ini BELUM memakai konsep PBO/OOP (belum ada instansiasi objek
 *   atau model data OOP). Semua fungsi ditulis sebagai `static` method prosedural.
 * - `System.out.print(...)` dan `System.out.printf(...)` di Java adalah padanan
 *   dari `cout <<` dan manipulator `<iomanip>` (`setw`, `left`, `right`) di C++.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen ini sengaja hanya memuat:
 * - 4 produk master acak non-sekuensial (BRG04, BRG19, BRG10, BRG13).
 * - Atribut satuan/ukuran barang sengaja dihilangkan agar mahasiswa menganalisis
 *   tipe data yang tepat dan melengkapinya menjadi 10 produk acak sesuai soal.
 * ============================================================================
 */

import java.util.Scanner; // First-Intro: pustaka standar Java untuk membaca input stream keyboard/stdin (padanan cin di C++)

public class Program_Kasir_2a40 {

    // ========================================================================
    // IDENTITAS TEMPLATE PROGRAM (WATERMARKING ATURAN 12)
    // ========================================================================
    static final String namaPengembang = "Rakhmat Dedi G";
    static final String namaMahasiswa  = "Budi Santoso";
    static final String npmMahasiswa   = "22081010099";
    static final String kelasMahasiswa = "IF-26-PBO";
    static final String versiProgram   = "Versi 2a40";

    // Konstanta batas ambang stok kritis untuk audit akhir shift (Safety Stock)
    static final int BATAS_STOK_KRITIS = 10;

    // ========================================================================
    // BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
    // ========================================================================

    /**
     * Prosedur cetakGarisPemisah
     * Mencetak karakter pembatas berulang sepanjang n kolom (padanan loop cout di C++).
     */
    static void cetakGarisPemisah(char karakter, int panjang) {
        for (int i = 0; i < panjang; i++) {
            System.out.print(karakter);
        }
        System.out.println();
    }

    /**
     * Prosedur tampilkanHeaderProgram
     * Menampilkan spanduk toko dan identitas lengkap (Aturan 12) di awal sesi.
     */
    static void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA");
        System.out.println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('=', 80);
        System.out.println("MODUL PEMBELAJARAN : " + versiProgram + " (Manajemen Stok Dinamis di RAM & Clean Main)");
        System.out.println("PENGEMBANG BASELINE: " + namaPengembang);
        System.out.println("IDENTITAS KASIR    : " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa);
        System.out.println("STATUS OTORISASI   : KASIR UTAMA TERVERIFIKASI SISTEM");
        cetakGarisPemisah('-', 80);
    }

    /**
     * Prosedur tampilkanFooterProgram
     * Menampilkan penutup shift operasional dan watermark identitas di akhir layar.
     */
    static void tampilkanFooterProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP");
        System.out.println("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!");
        cetakGarisPemisah('=', 80);
        System.out.println("Pengembang : " + namaPengembang + " (" + versiProgram + ")");
        System.out.println("Mahasiswa  : " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa);
        System.out.println("Status     : Shift Kasir Selesai & Database Buffer Dikosongkan");
        cetakGarisPemisah('=', 80);
    }

    /**
     * Prosedur tampilkanEtalase
     * Menampilkan katalog master 6 kolom beserta stok RAM terkini.
     * Format "%-4s" di Java printf adalah padanan dari `left << setw(4)` pada cout C++.
     */
    static void tampilkanEtalase(String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int jumlahMaster) {
        System.out.println();
        cetakGarisPemisah('-', 80);
        System.out.println("                      KATALOG ETALASE PRODUK TOKO AKTIF");
        cetakGarisPemisah('-', 80);
        System.out.printf("%-4s%-9s%-29s%-20s%6s%12s%n",
                "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)");
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++) {
            System.out.printf("%-4d%-9s%-29s%-20s%6d%12d%n",
                    (i + 1), kode[i], nama[i], kategori[i], stok[i], harga[i]);
        }
        cetakGarisPemisah('-', 80);
    }

    // ========================================================================
    // BAGIAN 2: FUNGSI KALKULASI, MUTASI STOK, & WAKTU SISTEM
    // ========================================================================

    static int hitungSubtotal(int harga, int kuantitas) {
        return harga * kuantitas;
    }

    static int hitungKembalian(int totalTagihan, int uangBayar) {
        return uangBayar - totalTagihan;
    }

    static String dapatkanWaktuSistem() {
        return "16-11-2026 10:30:00";
    }

    /**
     * Prosedur kurangiStokMaster (INTI MODUL V2a40: STATE MUTATION DI RAM)
     * Di Java, array adalah reference object, jadi mengirim `int[] stokMaster` otomatis
     * meneruskan referensi ke array asli di heap/RAM (mirip pointer decay array di C++).
     */
    static void kurangiStokMaster(int[] stokMaster, int[] keranjangIndeks, int[] keranjangQty, int jumlahItem) {
        for (int i = 0; i < jumlahItem; i++) {
            int idx = keranjangIndeks[i];
            stokMaster[idx] -= keranjangQty[i];
        }
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI VALIDASI PREDIKAT & INPUT DEFENSIF (BOOLEAN & GUARD)
    // ========================================================================

    static boolean isPilihanValid(int pilihan, int jumlahMaster) {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    static boolean isKuantitasValid(int kuantitas) {
        return (kuantitas > 0);
    }

    // Predikat V2a40: mencegah pembelian melebihi stok riil yang tersedia (anti-overselling)
    static boolean isStokCukup(int stokTersedia, int kuantitasBeli) {
        return (kuantitasBeli <= stokTersedia);
    }

    static boolean isUangKurang(int totalTagihan, int uangBayar) {
        return (uangBayar < totalTagihan);
    }

    static boolean isKonfirmasiValid(int pilihan) {
        return (pilihan == 0 || pilihan == 1);
    }

    /**
     * Fungsi bacaAngkaAman
     * Padanan `cin >>` defensif C++ menggunakan Scanner Java. Karena Java tidak punya
     * parameter `int&` / `out int`, array 1-elemen (`hasil[0]`, `isEof[0]`) dipakai
     * sebagai wadah output agar tetap prosedural tanpa membuat class pembungkus OOP.
     */
    static boolean bacaAngkaAman(Scanner input, int[] hasil, boolean[] isEof) {
        isEof[0] = false;
        if (!input.hasNext()) {
            isEof[0] = true;
            hasil[0] = -1;
            return false;
        }
        if (input.hasNextInt()) {
            hasil[0] = input.nextInt();
            return true;
        }
        input.next(); // Konsumsi token huruf yang salah agar tidak tersisa di buffer
        if (input.hasNextLine()) {
            input.nextLine(); // Buang sisa baris invalid (setara cin.ignore di C++)
        }
        hasil[0] = -1;
        return false;
    }

    // ========================================================================
    // BAGIAN 4: PROSEDUR REKAPITULASI PENUTUPAN SHIFT & AUDIT STOK AKHIR
    // ========================================================================

    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, String waktuTutup,
                                         String[] kode, String[] nama, int[] stok, int jumlahMaster) {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR");
        System.out.println("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT");
        cetakGarisPemisah('=', 80);
        System.out.printf("%-35s: %s WIB%n", "Waktu Penutupan Kasir", waktuTutup);
        System.out.printf("%-35s: %s (Kasir Shift Pagi)%n", "Operator Kasir Bertugas", namaMahasiswa);
        System.out.printf("%-35s: %d Orang%n", "Total Pelanggan Dilayani", totalPelanggan);
        System.out.printf("%-35s: Rp %d%n", "Total Omset Penjualan Bersih", totalOmset);
        cetakGarisPemisah('-', 80);
        if (totalPelanggan > 0) {
            int rataRata = totalOmset / totalPelanggan;
            System.out.printf("%-35s: Rp %d%n", "Rata-rata Transaksi / Pelanggan", rataRata);
        } else {
            System.out.printf("%-35s: Rp 0%n", "Rata-rata Transaksi / Pelanggan");
        }
        System.out.printf("%-35s: BALANCE / COCOK SESUAI SISTEM%n", "Status Kas Laci Transaksi");
        cetakGarisPemisah('-', 80);
        System.out.println("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:");
        for (int i = 0; i < jumlahMaster; i++) {
            String statusKritis = (stok[i] <= BATAS_STOK_KRITIS) ? " [STATUS: STOK KRITIS!]" : "";
            System.out.printf("- %s: %-27s: Sisa %d unit%s%n", kode[i], nama[i], stok[i], statusKritis);
        }
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION FUNCTION)
    // ========================================================================

    static int layaniTransaksiPelanggan(Scanner input, int noPelanggan, String[] kode, String[] nama,
                                        String[] kategori, int[] harga, int[] stok, int jumlahMaster) {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("                   PELAYANAN TRANSAKSI KONSUMEN #" + noPelanggan);
        cetakGarisPemisah('=', 80);

        final int KAPASITAS_KERANJANG = 10;
        int[] keranjangIndeks   = new int[KAPASITAS_KERANJANG];
        int[] keranjangQty      = new int[KAPASITAS_KERANJANG];
        int[] keranjangSubtotal = new int[KAPASITAS_KERANJANG];
        int jumlahItemKeranjang = 0;
        int tambahBarangLagi = 1;
        int[] angkaOut = new int[1];
        boolean[] eofOut = new boolean[1];

        do {
            tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

            int pilihanNomor = 0;
            int kuantitasBeli = 0;
            int idx = -1;
            int stokTersedia = 0;

            while (true) {
                do {
                    System.out.print("Pilih Nomor Barang (1 - " + jumlahMaster + "): ");
                    if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                        return 0;
                    }
                    pilihanNomor = angkaOut[0];
                    if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                        System.out.println("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.");
                    }
                } while (!isPilihanValid(pilihanNomor, jumlahMaster));

                idx = pilihanNomor - 1;
                int qtyDiKeranjang = 0;
                for (int i = 0; i < jumlahItemKeranjang; i++) {
                    if (keranjangIndeks[i] == idx) {
                        qtyDiKeranjang += keranjangQty[i];
                    }
                }
                stokTersedia = stok[idx] - qtyDiKeranjang;
                if (stokTersedia <= 0) {
                    System.out.println("[PERINGATAN] Stok produk ini sudah habis dialokasikan (0 unit tersisa). Pilih produk lain.");
                    continue;
                }
                break;
            }

            while (true) {
                System.out.print("Masukkan Kuantitas Pembelian (unit > 0): ");
                if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                    return 0;
                }
                kuantitasBeli = angkaOut[0];
                if (!isKuantitasValid(kuantitasBeli)) {
                    System.out.println("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.");
                    continue;
                }
                if (!isStokCukup(stokTersedia, kuantitasBeli)) {
                    System.out.println("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " + stokTersedia + " unit. Silakan ulangi.");
                    continue;
                }
                break;
            }

            // Check Phase selesai: simpan ke keranjang lokal (stok master belum dimutasi sebelum lunas)
            int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
            keranjangIndeks[jumlahItemKeranjang]   = idx;
            keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
            keranjangSubtotal[jumlahItemKeranjang] = subtotal;
            jumlahItemKeranjang++;

            System.out.println(">> " + nama[idx] + " (" + kuantitasBeli + " unit) berhasil ditambahkan ke keranjang.");

            if (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
                do {
                    System.out.print("\nTambah barang lain ke keranjang? (1: Ya / 0: Selesai): ");
                    if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                        tambahBarangLagi = 0;
                        break;
                    }
                    tambahBarangLagi = angkaOut[0];
                    if (!isKonfirmasiValid(tambahBarangLagi)) {
                        System.out.println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Selesai).");
                    }
                } while (!isKonfirmasiValid(tambahBarangLagi));
            } else {
                System.out.println("\n[INFO] Kapasitas maksimum buffer keranjang belanja telah penuh (10 item).");
                tambahBarangLagi = 0;
            }
        } while (tambahBarangLagi == 1);

        int totalTagihanBersih = 0;
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            totalTagihanBersih += keranjangSubtotal[i];
        }

        System.out.println();
        cetakGarisPemisah('-', 80);
        System.out.println("TOTAL TAGIHAN BELANJA PELANGGAN #" + noPelanggan + " : Rp " + totalTagihanBersih);
        cetakGarisPemisah('-', 80);

        int uangBayar = 0;
        do {
            System.out.print("Masukkan Nominal Uang Bayar Tunai (Rp): ");
            if (!bacaAngkaAman(input, angkaOut, eofOut)) {
                if (eofOut[0]) {
                    return 0;
                }
                uangBayar = 0;
            } else {
                uangBayar = angkaOut[0];
            }
            if (isUangKurang(totalTagihanBersih, uangBayar)) {
                int selisihKurang = totalTagihanBersih - uangBayar;
                System.out.println("[PERINGATAN] Uang pembayaran kurang sebesar Rp " + selisihKurang + "! Transaksi belum dapat diselesaikan.");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        // Commit Phase: pembayaran sah & lunas -> mutasi array stok master di RAM!
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        String waktuTransaksi = dapatkanWaktuSistem();

        // Cetak nota struk belanja (format "%03d" otomatis reset per pemanggilan, lebih aman dari setfill C++)
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("                    STRUK BELANJA WARUNG MAKMUR JAYA");
        System.out.println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('-', 80);
        System.out.printf("%-20s: TRX-%s%s-%03d%n", "No. Transaksi",
                waktuTransaksi.substring(0, 2), waktuTransaksi.substring(3, 5), noPelanggan);
        System.out.printf("%-20s: %s WIB%n", "Waktu Transaksi", waktuTransaksi);
        System.out.printf("%-20s: %s (Shift Pagi)%n", "Kasir Melayani", namaMahasiswa);
        cetakGarisPemisah('-', 80);
        System.out.printf("%-4s%-38s%-8s%-14s%14s%n",
                "No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)");
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            System.out.printf("%-4d%-38s%-8d%-14d%14d%n",
                    (i + 1), nama[idx], keranjangQty[i], harga[idx], keranjangSubtotal[i]);
        }

        cetakGarisPemisah('-', 80);
        System.out.printf("%-64s%14d%n", "TOTAL TAGIHAN BERSIH", totalTagihanBersih);
        System.out.printf("%-64s%14d%n", "UANG BAYAR TUNAI", uangBayar);
        System.out.printf("%-64s%14d%n", "UANG KEMBALIAN", uangKembalian);
        cetakGarisPemisah('=', 80);
        System.out.println("INFORMASI LAYANAN KONSUMEN & KEBIJAKAN TOKO:");
        System.out.println("1. Barang yang sudah dibeli dapat ditukar dalam 1x24 jam (membawa struk asli).");
        System.out.println("2. Layanan pesan antar gratis seputaran Kampus Universitas Teknokrat Indonesia.");
        System.out.println("3. Hubungi Layanan Pelanggan kami via WhatsApp: 0811-7200-2026.");
        cetakGarisPemisah('=', 80);

        return totalTagihanBersih;
    }

    // ========================================================================
    // BAGIAN 6: FUNGSI UTAMA (CLEAN MAIN ROUTINE <= 35 BARIS)
    // ========================================================================

    public static void main(String[] args) {
        final int JUMLAH_MASTER = 4;
        String[] kodeBarang     = {"BRG04", "BRG19", "BRG10", "BRG13"};
        String[] namaBarang     = {"Minyak Goreng Kelapa 1 L", "Kecap Manis Botol 275 ml", "Biskuit Gandum Kaleng", "Mie Instan Kuah Soto 80 g"};
        String[] kategoriBarang = {"Sembako", "Bumbu Dapur", "Makanan Ringan", "Makanan Cepat Saji"};
        int[] hargaBarang       = {28500, 13000, 27000, 3500};
        int[] stokBarang        = {15, 30, 12, 85}; // Array stok dinamis di RAM
        int totalPelangganDilayani = 0, totalOmsetHarian = 0, lanjutSesiKasir = 1;
        Scanner input = new Scanner(System.in);
        int[] angkaOut = new int[1];
        boolean[] eofOut = new boolean[1];

        tampilkanHeaderProgram();
        do {
            totalPelangganDilayani++;
            totalOmsetHarian += layaniTransaksiPelanggan(input, totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, JUMLAH_MASTER);
            do {
                System.out.print("\nLayani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ");
                if (!bacaAngkaAman(input, angkaOut, eofOut) && eofOut[0]) {
                    lanjutSesiKasir = 0;
                    break;
                }
                lanjutSesiKasir = angkaOut[0];
                if (!isKonfirmasiValid(lanjutSesiKasir)) {
                    System.out.println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).");
                }
            } while (!isKonfirmasiValid(lanjutSesiKasir));
        } while (lanjutSesiKasir == 1);

        cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, JUMLAH_MASTER);
        tampilkanFooterProgram();
        input.close();
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (IN-MEMORY STOCK & CLEAN MAIN):
 *    [Titik Masuk: main(String[] args)]
 *          │
 *          ├──> Inisialisasi 4 Produk Master & stokBarang[] di Heap JVM (RAM)
 *          ├──> tampilkanHeaderProgram() (Cetak identitas Aturan 12)
 *          │
 *          └──> [PERULANGAN MULTI-SESI KASIR (do-while)]:
 *                    │
 *                    ├──> totalPelangganDilayani++
 *                    ├──> layaniTransaksiPelanggan(..., stokBarang, JUMLAH_MASTER)
 *                    │         ├──> tampilkanEtalase() -> Tampilkan sisa stok real-time
 *                    │         ├──> Validasi nomor + kuantitas > 0 + isStokCukup()
 *                    │         ├──> Simpan ke buffer keranjang lokal (Check Phase)
 *                    │         ├──> Validasi bayar tunai via isUangKurang()
 *                    │         ├──> kurangiStokMaster() -> Mutasi stok di RAM (Commit Phase)
 *                    │         ├──> Cetak struk via System.out.printf()
 *                    │         └──> RETURN totalTagihanBersih ke main()
 *                    │
 *                    ├──> totalOmsetHarian += tagihanSesi
 *                    └──> Konfirmasi lanjut sesi (1: Ya / 0: Tutup Kasir)
 *          │
 *          ├──> cetakLaporanRekapitulasi(..., stokBarang, ...) -> Audit stok akhir shift
 *          ├──> tampilkanFooterProgram()
 *          └──> [Selesai: input.close() & keluar normal]
 *
 * 2. CATATAN TEKNIS & PEMBEDA BAHASA (DEEP-DIVE):
 *    - Wrapper Class Prosedural vs OOP Murni:
 *      Di Java, `public class Program_Kasir_2a40` wajib ada karena compiler `javac`
 *      mengharuskan nama file sama persis dengan nama class utama. Seluruh fungsi
 *      memakai modifier `static` agar dapat dipanggil langsung tanpa `new` (belum OOP).
 *    - Mekanisme Mutasi Array `int[]` di JVM:
 *      Java selalu meneruskan argumen secara pass-by-value, namun untuk array, nilai
 *      yang disalin adalah alamat referensi ke objek array di Heap JVM. Akibatnya,
 *      `stokMaster[idx] -= ...` di `kurangiStokMaster()` langsung memodifikasi
 *      `stokBarang[]` di `main()` — berperilaku identik dengan pointer decay di C++.
 *    - Mengapa `System.out.printf("%03d", ...)` Lebih Aman dari `setfill('0')` C++:
 *      Pada C++, `cout << setfill('0')` mengubah state stream secara permanen hingga
 *      di-reset. Di Java, format specifier `%03d` hanya berlaku untuk satu argumen itu
 *      saja sehingga tidak pernah "bocor" ke baris cetakan berikutnya.
 *    - Penanganan `Scanner` & Simulasi Out-Parameter (`int[]`, `boolean[]`):
 *      Berbeda dari `cin >>` C++ yang mendukung `int&`, Java tidak punya pass-by-reference
 *      untuk tipe primitif. Memakai array 1-elemen (`angkaOut[0]`) adalah trik prosedural
 *      bersih sebelum mengenal pengembalian objek/record di versi OOP.
 *    - Penanganan Error Fatal di Java:
 *      Pada versi mendatang (misal Seri 2b File I/O), jika terjadi error fatal yang
 *      memaksa program berhenti seketika, Java menggunakan `System.exit(1)` sebagai
 *      padanan `return 1` / `exit(1)` di C++.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Jebakan `Scanner.nextLine()` setelah `hasNextInt() == false`:
 *      `nextInt()` meninggalkan karakter newline `\n` di buffer. Jika langsung memanggil
 *      `nextLine()` saat `hasNextInt()` gagal, `nextLine()` hanya memakan `\n` sisa
 *      dan token hurufnya tetap tertinggal sehingga memicu infinite loop! Solusinya:
 *      panggil `input.next()` dulu untuk membuang token salah, baru `nextLine()`.
 *    - Membuka banyak `new Scanner(System.in)` di dalam fungsi berulang:
 *      Membuat dan menutup `Scanner(System.in)` berulang kali akan menutup `System.in`
 *      secara permanen. Cukup buat satu `Scanner` di `main()` dan oper sebagai parameter.
 *    - Lupa mencetak `%n` alih-alih `\n` di `System.out.printf`:
 *      Di `printf` Java, `%n` menghasilkan pemisah baris portabel sesuai OS (`\r\n` di
 *      Windows, `\n` di Linux/macOS), sama seperti `cout << "\n"` di C++.
 */
