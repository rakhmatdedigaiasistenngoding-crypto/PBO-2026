/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 2b10 (Operasi Berkas Teks CSV: Ingesti Katalog Master) - Edisi Java
 * Bahasa       : Java (OpenJDK 21 LTS - Paradigma Prosedural Modular)
 * Target UI    : JavaFX (Aplikasi Desktop POS Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 2b10 (EVOLUSI DARI VERSI 2a40):
 * Pada versi ini, sistem kasir Warung Makmur Jaya memasuki Seri 2b (File I/O
 * & Persistensi Data) dengan memisahkan data produk dari logika program:
 * 1. Pemisahan Logika & Data (Separation of Concerns):
 *    Data master barang tidak lagi di-hardcode di dalam method main(). Seluruh
 *    daftar produk dibaca dari berkas eksternal 'katalog_master.csv'.
 * 2. Ingesti & Deserialisasi Berkas CSV via muatKatalogDariCSV():
 *    Program membuka berkas teks CSV dengan BufferedReader, melewati baris header,
 *    memecah token koma (','), membersihkan spasi/CRLF via trim(), serta
 *    mengonversi teks harga & stok menjadi int di memori RAM.
 * 3. Defensive File Guarding & Graceful Termination:
 *    Jika 'katalog_master.csv' tidak ditemukan atau kosong, sistem mencetak
 *    pesan [GALAT FATAL] secara ramah dan berhenti tertib dengan exit code 1.
 * 4. Integrasi Penuh Transaksi Multi-Sesi & Clean Main:
 *    Alur transaksi kasir, validasi stok real-time, mutasi stok di RAM, dan
 *    rekapitulasi shift tetap berjalan utuh dengan main() <= 35 baris.
 *
 * EDUKASI STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ATURAN 4.3):
 * - Oracle Java Code Conventions menganjurkan:
 *   * PascalCase       -> nama class (Program_Kasir_2b10)
 *   * camelCase        -> nama method/prosedur & variabel lokal (muatKatalogDariCSV)
 *   * UPPER_SNAKE_CASE -> konstanta static final (KAPASITAS_MAKSIMAL)
 * - Catatan Kompromi Penamaan Template (Aturan 12 vs Aturan 4.3):
 *   Variabel identitas template (namaPengembang, namaMahasiswa, npmMahasiswa,
 *   kelasMahasiswa, versiProgram) tetap memakai gaya camelCase meskipun berstatus
 *   static final agar mahasiswa mudah mengenali dan menyelaraskannya dengan
 *   template variabel lintas 9 bahasa sesuai ketentuan Aturan 12.
 *
 * PERBANDINGAN SINTAKS DENGAN C++ (BASELINE LEARNING - ATURAN 13):
 * - Pembungkus Class: Berbeda dengan C++ yang mengizinkan fungsi bebas di luar
 *   class, sintaks Java mewajibkan seluruh method dan konstanta berada di dalam
 *   `public class Program_Kasir_2b10`. Di versi 2b10 ini, kita BELUM menerapkan
 *   konsep PBO (Object/Instance), sehingga seluruh fungsi dibuat `static` agar
 *   berperilaku layaknya prosedur/fungsi prosedural di C++.
 * - Output & Input: `System.out.println(...)` dan `System.out.printf(...)` di Java
 *   adalah padanan dari `cout <<` dan `setw()` di C++, sedangkan `Scanner(System.in)`
 *   menjadi padanan `cin >>` untuk membaca input terminal.
 *
 * METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Program acuan dosen ini hanya memuat 4 produk contoh dari berkas CSV eksternal
 * dan sengaja menghilangkan atribut satuan/ukuran produk. Mahasiswa bertugas
 * memperluas katalog menjadi 10 produk acak pada berkas CSV mandiri, melengkapi
 * atribut satuan ukuran berakhiran NPM, serta menambahkan fitur pembatalan item,
 * diskon paritas NPM, format Rupiah, dan audit stok kritis.
 * ============================================================================
 */

import java.io.BufferedReader;           // [BARU V2b10] Pembaca berkas teks baris demi baris secara efisien dengan buffer RAM
import java.io.IOException;              // [BARU V2b10] Kelas exception standar saat berkas hilang atau gagal dibaca
import java.nio.charset.StandardCharsets;// [BARU V2b10] Konstanta encoding UTF-8 standar agar pembacaan CSV konsisten lintas OS
import java.nio.file.Files;              // [BARU V2b10] Utilitas modern NIO untuk membuka berkas fisik menjadi BufferedReader
import java.nio.file.Paths;              // [BARU V2b10] Pengonversi string nama berkas menjadi objek Path sistem operasi
import java.util.Scanner;                // Pustaka input terminal interaktif (padanan std::cin di C++)

public class Program_Kasir_2b10 {

    // ========================================================================
    // IDENTITAS TEMPLATE PROGRAM & PENGEMBANG (ATURAN 12 - WATERMARKING)
    // ========================================================================
    static final String namaPengembang = "Rakhmat Dedi G";
    static final String namaMahasiswa  = "Budi Santoso";
    static final String npmMahasiswa   = "22081010099";
    static final String kelasMahasiswa = "IF-26-PBO";
    static final String versiProgram   = "Versi 2b10";

    // Scanner tunggal untuk seluruh sesi terminal agar aliran System.in tidak putus
    private static final Scanner INPUT_TERMINAL = new Scanner(System.in);

    // ========================================================================
    // BAGIAN 1: PROSEDUR DEKORATIF & TAMPILAN ANTARMUKA (VOID PROCEDURES)
    // ========================================================================

    /**
     * Prosedur cetakGarisPemisah
     * Mencetak garis pembatas horizontal dari karakter tertentu sepanjang n kolom.
     */
    static void cetakGarisPemisah(char karakter, int panjang) {
        StringBuilder garis = new StringBuilder(panjang);
        for (int i = 0; i < panjang; i++) {
            garis.append(karakter);
        }
        System.out.println(garis.toString());
    }

    /**
     * Prosedur tampilkanHeaderProgram
     * Mencetak spanduk pembuka sistem POS Warung Makmur Jaya beserta identitas
     * pengembang dan template biodata mahasiswa di awal eksekusi terminal.
     */
    static void tampilkanHeaderProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("           SISTEM KASIR POINT OF SALE (POS) WARUNG MAKMUR JAYA");
        System.out.println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('=', 80);
        System.out.println("MODUL PEMBELAJARAN : " + versiProgram + " (Ingesti Master Katalog CSV & Clean Main)");
        System.out.println("PENGEMBANG SISTEM  : " + namaPengembang);
        System.out.println("OPERATOR MAHASISWA : " + namaMahasiswa + " | NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa);
        cetakGarisPemisah('-', 80);
    }

    /**
     * Prosedur tampilkanFooterProgram
     * Mencetak informasi penutup resmi dan watermark identitas di akhir program.
     */
    static void tampilkanFooterProgram() {
        cetakGarisPemisah('=', 80);
        System.out.println("           OPERASIONAL KASIR WARUNG MAKMUR JAYA RESMI DITUTUP");
        System.out.println("      Terima kasih atas dedikasi pelayanan kasir hari ini. Sukses Selalu!");
        cetakGarisPemisah('=', 80);
        System.out.println("Versi Modul : " + versiProgram + " | Pengembang: " + namaPengembang);
        System.out.println("Mahasiswa   : " + namaMahasiswa + " (NPM: " + npmMahasiswa + " | Kelas: " + kelasMahasiswa + ")");
        System.out.println("Status      : Shift Kasir Selesai & Database Buffer Dikosongkan");
        cetakGarisPemisah('=', 80);
    }

    /**
     * Prosedur tampilkanEtalase
     * Menampilkan daftar produk aktif hasil pembacaan berkas CSV dalam tabel 6 kolom.
     * Catatan: Kolom satuan/ukuran sengaja dihilangkan (The Missing Code Method).
     */
    static void tampilkanEtalase(String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int jumlahMaster) {
        System.out.println();
        cetakGarisPemisah('-', 80);
        System.out.println("            KATALOG ETALASE PRODUK TOKO AKTIF (SUMBER: CSV)");
        cetakGarisPemisah('-', 80);
        // printf di Java menggantikan manipulator left/right + setw() milik C++
        System.out.printf("%-4s%-9s%-34s%-16s%6s%11s%n",
                "No", "Kode", "Nama Produk", "Kategori", "Stok", "Harga (Rp)");
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahMaster; i++) {
            System.out.printf("%-4d%-9s%-34s%-16s%6d%11d%n",
                    (i + 1), kode[i], nama[i], kategori[i], stok[i], harga[i]);
        }
        cetakGarisPemisah('-', 80);
    }

    // ========================================================================
    // BAGIAN 2: OPERASI BERKAS EKSTERNAL CSV (FILE I/O & DESERIALIZATION - BARU!)
    // ========================================================================

    /**
     * Fungsi trimTeks
     * Menghapus spasi, tabulasi, dan karakter carriage return ('\r' dari format
     * Windows CRLF) di awal maupun akhir string hasil pembacaan berkas teks.
     */
    static String trimTeks(String teks) {
        return (teks == null) ? "" : teks.trim();
    }

    /**
     * Fungsi muatKatalogDariCSV
     * Membuka berkas master katalog CSV, melewati baris header, memecah 5 kolom
     * per baris, mengonversi harga & stok ke integer, dan mengisi array paralel.
     * Mengembalikan:
     * - >= 1 : jumlah produk yang berhasil dimuat ke RAM.
     * - 0    : berkas ada tetapi kosong atau tidak memiliki baris data valid.
     * - -1   : berkas gagal dibuka / tidak ditemukan (Defensive File Guarding).
     */
    static int muatKatalogDariCSV(String namaBerkas, String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int kapasitasMaksimal) {
        // try-with-resources otomatis menutup BufferedReader begitu blok selesai (padanan berkas.close() di C++)
        try (BufferedReader berkas = Files.newBufferedReader(Paths.get(namaBerkas), StandardCharsets.UTF_8)) {
            // Baca dan abaikan baris pertama (Header Row: kode,nama,kategori,harga,stok)
            String barisHeader = berkas.readLine();
            if (barisHeader == null) {
                return 0; // Berkas benar-benar kosong (0 byte)
            }

            int jumlahTerbaca = 0;
            String baris;
            // Baca baris data produk satu per satu hingga EOF atau kapasitas array penuh
            while ((baris = berkas.readLine()) != null && jumlahTerbaca < kapasitasMaksimal) {
                String barisBersih = trimTeks(baris);
                if (barisBersih.isEmpty()) {
                    continue; // Lewati baris kosong di tengah/akhir berkas
                }

                // String.split(",", -1) memecah teks koma (padanan getline + stringstream di C++)
                String[] token = barisBersih.split(",", -1);
                if (token.length >= 5) {
                    try {
                        // Deserialisasi: Integer.parseInt adalah padanan std::stoi() di C++
                        int nilaiHarga = Integer.parseInt(trimTeks(token[3]));
                        int nilaiStok  = Integer.parseInt(trimTeks(token[4]));

                        kode[jumlahTerbaca]     = trimTeks(token[0]);
                        nama[jumlahTerbaca]     = trimTeks(token[1]);
                        kategori[jumlahTerbaca] = trimTeks(token[2]);
                        harga[jumlahTerbaca]    = nilaiHarga;
                        stok[jumlahTerbaca]     = nilaiStok;
                        jumlahTerbaca++;
                    } catch (NumberFormatException ex) {
                        // Abaikan baris yang gagal dikonversi agar program tidak langsung crash
                        continue;
                    }
                }
            }
            return jumlahTerbaca;
        } catch (IOException ex) {
            // Berkas tidak ditemukan atau gagal diakses: kirim sinyal -1 ke main()
            return -1;
        }
    }

    // ========================================================================
    // BAGIAN 3: FUNGSI KALKULASI, WAKTU SISTEM, & VALIDASI PREDIKAT (GUARDING)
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
     * Fungsi buatNomorTransaksi
     * Membentuk ID struk berformat TRX-DDMM-XXX (contoh: TRX-1611-001).
     */
    static String buatNomorTransaksi(String waktuTransaksi, int noPelanggan) {
        return String.format("TRX-%s%s-%03d",
                waktuTransaksi.substring(0, 2),
                waktuTransaksi.substring(3, 5),
                noPelanggan);
    }

    static boolean isPilihanValid(int pilihan, int jumlahMaster) {
        return (pilihan >= 1 && pilihan <= jumlahMaster);
    }

    static boolean isKuantitasValid(int kuantitas) {
        return (kuantitas > 0);
    }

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
     * Fungsi bacaBilanganAman
     * Helper input numerik defensif agar huruf/simbol tidak merusak aliran Scanner.
     */
    static int bacaBilanganAman(String labelPrompt, int nilaiFallback) {
        System.out.print(labelPrompt);
        if (!INPUT_TERMINAL.hasNextLine()) {
            return nilaiFallback;
        }
        String masukan = INPUT_TERMINAL.nextLine().trim();
        try {
            return Integer.parseInt(masukan);
        } catch (NumberFormatException ex) {
            return nilaiFallback;
        }
    }

    static int mintaKonfirmasiLanjutSesi() {
        int lanjut = -1;
        do {
            System.out.println();
            lanjut = bacaBilanganAman("Layani transaksi pelanggan berikutnya? (1: Ya / 0: Tutup Kasir): ", -1);
            if (!isKonfirmasiValid(lanjut)) {
                System.out.println("[PERINGATAN] Masukan salah! Harap ketik angka 1 (Ya) atau 0 (Tutup Kasir).");
            }
        } while (!isKonfirmasiValid(lanjut));
        return lanjut;
    }

    // ========================================================================
    // BAGIAN 4: PROSEDUR MUTASI STOK & REKAPITULASI PENUTUPAN SHIFT
    // ========================================================================

    static void kurangiStokMaster(int[] stokMaster, int[] keranjangIndeks, int[] keranjangQty, int jumlahItemKeranjang) {
        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            stokMaster[idx] -= keranjangQty[i];
        }
    }

    static void cetakLaporanRekapitulasi(int totalPelanggan, int totalOmset, String waktuTutup, String[] kode, String[] nama, int[] stok, int jumlahMaster) {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("           LAPORAN REKAPITULASI PENUTUPAN OPERASIONAL SHIFT KASIR");
        System.out.println("       WARUNG MAKMUR JAYA - PUSAT DISTRIBUSI SEMBAKO & MINUMAN RAKYAT");
        cetakGarisPemisah('=', 80);
        System.out.printf("%-35s: %s WIB%n", "Waktu Penutupan Kasir", waktuTutup);
        System.out.printf("%-35s: %s (NPM: %s)%n", "Operator Kasir Bertugas", namaMahasiswa, npmMahasiswa);
        System.out.printf("%-35s: %d Orang%n", "Total Pelanggan Dilayani", totalPelanggan);
        System.out.printf("%-35s: Rp %d%n", "Total Omset Penjualan Bersih", totalOmset);
        cetakGarisPemisah('-', 80);
        int rataRata = (totalPelanggan > 0) ? (totalOmset / totalPelanggan) : 0;
        System.out.printf("%-35s: Rp %d%n", "Rata-rata Transaksi / Pelanggan", rataRata);
        System.out.printf("%-35s: BALANCE / COCOK SESUAI SISTEM%n", "Status Kas Laci Transaksi");
        cetakGarisPemisah('-', 80);
        System.out.println("AUDIT SISA STOK MASTER TOKO DI MEMORI RAM:");
        for (int i = 0; i < jumlahMaster; i++) {
            String statusKritis = (stok[i] <= 10) ? " [STATUS: STOK KRITIS!]" : "";
            System.out.printf("- %s: %-30s : Sisa %d unit%s%n", kode[i], nama[i], stok[i], statusKritis);
        }
        cetakGarisPemisah('=', 80);
    }

    // ========================================================================
    // BAGIAN 5: FUNGSI ORKESTRASI SESI TRANSAKSI KASIR (HIGH-LEVEL SESSION)
    // ========================================================================

    static int layaniTransaksiPelanggan(int noPelanggan, String[] kode, String[] nama, String[] kategori, int[] harga, int[] stok, int jumlahMaster) {
        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("                   PELAYANAN TRANSAKSI KONSUMEN #" + noPelanggan);
        cetakGarisPemisah('=', 80);

        final int KAPASITAS_KERANJANG = 10;
        int[] keranjangIndeks = new int[KAPASITAS_KERANJANG];
        int[] keranjangQty = new int[KAPASITAS_KERANJANG];
        int[] keranjangSubtotal = new int[KAPASITAS_KERANJANG];
        int jumlahItemKeranjang = 0;
        int tambahBarangLagi = 1;

        do {
            tampilkanEtalase(kode, nama, kategori, harga, stok, jumlahMaster);

            int pilihanNomor = 0;
            do {
                String promptPilih = "Pilih Nomor Barang (1 - " + jumlahMaster + "): ";
                pilihanNomor = bacaBilanganAman(promptPilih, -1);
                if (!isPilihanValid(pilihanNomor, jumlahMaster)) {
                    System.out.println("[PERINGATAN] Nomor produk tidak ditemukan dalam etalase! Silakan ulangi.");
                }
            } while (!isPilihanValid(pilihanNomor, jumlahMaster));

            int idx = pilihanNomor - 1;

            int kuantitasBeli = 0;
            do {
                kuantitasBeli = bacaBilanganAman("Masukkan Kuantitas Pembelian (unit > 0): ", -1);
                if (!isKuantitasValid(kuantitasBeli)) {
                    System.out.println("[PERINGATAN] Kuantitas harus berupa bilangan bulat positif (> 0)! Silakan ulangi.");
                } else if (!isStokCukup(stok[idx], kuantitasBeli)) {
                    System.out.println("[PERINGATAN] Stok tidak mencukupi! Sisa stok tersedia hanya: " + stok[idx] + " unit. Silakan ulangi.");
                }
            } while (!isKuantitasValid(kuantitasBeli) || !isStokCukup(stok[idx], kuantitasBeli));

            int subtotal = hitungSubtotal(harga[idx], kuantitasBeli);
            keranjangIndeks[jumlahItemKeranjang]   = idx;
            keranjangQty[jumlahItemKeranjang]      = kuantitasBeli;
            keranjangSubtotal[jumlahItemKeranjang] = subtotal;
            jumlahItemKeranjang++;

            System.out.println(">> " + nama[idx] + " (" + kuantitasBeli + " unit) berhasil ditambahkan ke keranjang.");

            if (jumlahItemKeranjang < KAPASITAS_KERANJANG) {
                do {
                    System.out.println();
                    tambahBarangLagi = bacaBilanganAman("Tambah barang lain ke keranjang? (1: Ya / 0: Selesai): ", -1);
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
            uangBayar = bacaBilanganAman("Masukkan Nominal Uang Bayar Tunai (Rp): ", 0);
            if (isUangKurang(totalTagihanBersih, uangBayar)) {
                int selisihKurang = totalTagihanBersih - uangBayar;
                System.out.println("[PERINGATAN] Uang pembayaran kurang sebesar Rp " + selisihKurang + "! Transaksi belum dapat diselesaikan.");
            }
        } while (isUangKurang(totalTagihanBersih, uangBayar));

        int uangKembalian = hitungKembalian(totalTagihanBersih, uangBayar);
        kurangiStokMaster(stok, keranjangIndeks, keranjangQty, jumlahItemKeranjang);

        String waktuTransaksi = dapatkanWaktuSistem();
        String nomorTransaksi = buatNomorTransaksi(waktuTransaksi, noPelanggan);

        System.out.println();
        cetakGarisPemisah('=', 80);
        System.out.println("                    STRUK BELANJA WARUNG MAKMUR JAYA");
        System.out.println("   Jl. ZA. Pagar Alam No. 9-11, Labuhan Ratu, Kedaton, Bandar Lampung");
        System.out.println("       (Seputaran Kampus Universitas Teknokrat Indonesia) | WA: 0811-7200-2026");
        cetakGarisPemisah('-', 80);
        System.out.printf("%-20s: %s%n", "No. Transaksi", nomorTransaksi);
        System.out.printf("%-20s: %s WIB%n", "Waktu Transaksi", waktuTransaksi);
        System.out.printf("%-20s: %s (NPM: %s)%n", "Kasir Melayani", namaMahasiswa, npmMahasiswa);
        cetakGarisPemisah('-', 80);
        System.out.printf("%-4s%-35s%-8s%-14s%17s%n", "No", "Nama Barang", "Qty", "Harga (Rp)", "Subtotal (Rp)");
        cetakGarisPemisah('-', 80);

        for (int i = 0; i < jumlahItemKeranjang; i++) {
            int idx = keranjangIndeks[i];
            System.out.printf("%-4d%-35s%-8d%-14d%17d%n",
                    (i + 1), nama[idx], keranjangQty[i], harga[idx], keranjangSubtotal[i]);
        }

        cetakGarisPemisah('-', 80);
        System.out.printf("%-61s%17d%n", "TOTAL TAGIHAN BERSIH", totalTagihanBersih);
        System.out.printf("%-61s%17d%n", "UANG BAYAR TUNAI", uangBayar);
        System.out.printf("%-61s%17d%n", "UANG KEMBALIAN", uangKembalian);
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
        final int KAPASITAS_MAKSIMAL = 20;
        String[] kodeBarang = new String[KAPASITAS_MAKSIMAL];
        String[] namaBarang = new String[KAPASITAS_MAKSIMAL];
        String[] kategoriBarang = new String[KAPASITAS_MAKSIMAL];
        int[] hargaBarang = new int[KAPASITAS_MAKSIMAL];
        int[] stokBarang = new int[KAPASITAS_MAKSIMAL];
        final String NAMA_BERKAS_CSV = "katalog_master.csv";

        tampilkanHeaderProgram();
        System.out.println("[INFO SISTEM] Membuka berkas master: " + NAMA_BERKAS_CSV + " ...");
        int jumlahMaster = muatKatalogDariCSV(NAMA_BERKAS_CSV, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, KAPASITAS_MAKSIMAL);
        if (jumlahMaster <= 0) {
            System.out.println("[GALAT FATAL] Berkas '" + NAMA_BERKAS_CSV + "' tidak ditemukan atau kosong!");
            tampilkanFooterProgram();
            System.exit(1);
        }
        System.out.println("[INFO SISTEM] Berhasil memuat " + jumlahMaster + " produk aktif ke dalam memori kerja (RAM).");

        int totalPelangganDilayani = 0;
        int totalOmsetHarian = 0;
        int lanjutSesiKasir = 1;
        do {
            totalPelangganDilayani++;
            totalOmsetHarian += layaniTransaksiPelanggan(totalPelangganDilayani, kodeBarang, namaBarang, kategoriBarang, hargaBarang, stokBarang, jumlahMaster);
            lanjutSesiKasir = mintaKonfirmasiLanjutSesi();
        } while (lanjutSesiKasir == 1);

        cetakLaporanRekapitulasi(totalPelangganDilayani, totalOmsetHarian, dapatkanWaktuSistem(), kodeBarang, namaBarang, stokBarang, jumlahMaster);
        tampilkanFooterProgram();
    }
}

// ============================================================================
// FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
// ============================================================================
/**
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (CSV INGESTION & CLEAN MAIN):
 *    [Titik Masuk: main()]
 *          |
 *          +--> Alokasi Array Paralel RAM (kode, nama, kategori, harga, stok)
 *          +--> tampilkanHeaderProgram() [Cetak identitas & watermark]
 *          +--> muatKatalogDariCSV("katalog_master.csv", ...)
 *          |         |
 *          |         +--[Berkas Hilang / Kosong (<= 0)]
 *          |         |     +--> Cetak [GALAT FATAL]
 *          |         |     +--> tampilkanFooterProgram()
 *          |         |     +--> System.exit(1) (Graceful Termination)
 *          |         |
 *          |         +--[Sukses (> 0)]
 *          |               +--> Info jumlah produk termuat ke RAM
 *          |               +--> [DO-WHILE MULTI-SESI KASIR]:
 *          |                         +--> layaniTransaksiPelanggan(...)
 *          |                         |      +--> tampilkanEtalase()
 *          |                         |      +--> Validasi nomor, qty, & stok
 *          |                         |      +--> Validasi pembayaran tunai
 *          |                         |      +--> kurangiStokMaster() in-place
 *          |                         |      +--> Cetak Struk (TRX-DDMM-XXX)
 *          |                         |      +--> RETURN totalTagihanBersih
 *          |                         +--> Akumulasi totalOmsetHarian
 *          |                         +--> mintaKonfirmasiLanjutSesi()
 *          +--> cetakLaporanRekapitulasi(...) [Audit omset & sisa stok akhir]
 *          +--> tampilkanFooterProgram()
 *          +--> [Selesai: Exit Code 0]
 *
 * 2. DEEP-DIVE PUSTAKA BARU & CATATAN TEKNIS JAVA (ATURAN 21 & 13):
 *    - java.nio.file.Files & java.io.BufferedReader:
 *      Padanan langsung dari `std::ifstream` di C++. `Files.newBufferedReader(...)`
 *      membuka aliran baca dengan buffer RAM (default 8 KB) serta mengunci encoding
 *      `StandardCharsets.UTF_8` agar karakter tidak rusak antara Windows/Linux.
 *      Pola `try (BufferedReader berkas = ...)` disebut *try-with-resources* yang
 *      menjamin file handle ditutup otomatis walau terjadi exception (mirip RAII C++).
 *    - String.split(",", -1) & Integer.parseInt():
 *      `split(",", -1)` memecah baris CSV menjadi array String (padanan `stringstream`
 *      + `getline(..., ',')` di C++). Argumen kedua `-1` penting agar kolom kosong
 *      di ujung baris tidak dibuang oleh Java. `Integer.parseInt()` adalah padanan
 *      `std::stoi()` yang melempar `NumberFormatException` jika teks bukan angka.
 *    - System.exit(1):
 *      Di C++, `main()` mengembalikan `int` (`return 1;`). Di Java, `main` bertipe
 *      `void`, sehingga untuk mengirim status kegagalan ke sistem operasi dipakai
 *      `System.exit(1)`.
 *
 * 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa Melewati Baris Header CSV:
 *      Jika `berkas.readLine()` pertama tidak dipanggil sebelum loop `while`, baris
 *      header `"kode,nama,kategori,harga,stok"` akan gagal di-parse oleh
 *      `Integer.parseInt("harga")`.
 *    - Kebocoran Buffer Scanner (`nextInt()` vs `nextLine()`):
 *      Memanggil `nextInt()` lalu `nextLine()` sering meninggalkan `\n` di buffer.
 *      Solusi di program ini: selalu baca sebaris penuh via `nextLine().trim()` lalu
 *      konversi dengan `Integer.parseInt()` di dalam `bacaBilanganAman()`.
 *    - Lupa Menutup File Handle / Tidak Pakai try-with-resources:
 *      Jika berkas tidak ditutup setelah dibaca, sistem operasi Windows bisa
 *      mengunci berkas CSV tersebut sehingga tidak bisa diedit aplikasi lain.
 */
