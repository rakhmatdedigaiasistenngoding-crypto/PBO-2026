/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : 1c30 (Keranjang Belanja Multi-Item Statis & Subtotal) - Edisi Java
 * Bahasa       : Java (OpenJDK 21 - Komparasi Sintaks dari Baseline C++)
 * Target UI    : JavaFX (Aplikasi Kasir Desktop Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1c30:
 * Pada versi ini, sistem kasir Warung Makmur Jaya naik level untuk melayani
 * TRANSAKSI JAMAK (Multi-Item Shopping Cart) memakai ALOKASI SLOT STATIS
 * (Slot Belanja 1 dan Slot Belanja 2) tanpa perulangan.
 *
 * 💡 MENGAPA MENGGUNAKAN SLOT STATIS TANPA LOOP?
 * Materi Perulangan (Looping: for/while/do-while) baru akan dipelajari di
 * Seri 1d. Tanpa looping, cara menampung lebih dari 1 barang dalam satu struk
 * adalah menyiapkan beberapa wadah variabel terpisah (Slot 1 & Slot 2), lalu
 * memproses pencocokan kode dan perkalian subtotalnya secara berurutan.
 * Pendekatan ini sengaja dibuat agar kamu merasakan langsung betapa repotnya
 * menyalin logika yang sama berkali-kali—supaya nanti di Seri 1d kamu makin
 * paham mengapa looping itu penyelamat hidup programmer!
 *
 * 💡 FORMULA BISNIS VERSI 1c30:
 * 1. Subtotal Slot = Jumlah Beli (qty) * Harga Satuan (harga)
 * 2. Total Tagihan = subtotal1 + subtotal2
 *
 * 💡 STRUKTUR DATA & PARADIGMA (PROSEDURAL TANPA OOP & TANPA LOOP):
 * - Tetap memakai matriks 2D homogen dari Versi 1b1:
 *   * barangString[3][4] : Matriks teks [Kode, Nama, Merk, Kategori]
 *   * barangInt[3][1]    : Matriks angka [Harga]
 * - Berbeda dengan C++ yang bisa menulis `int main()` langsung, Java mewajibkan
 *   kode berada di dalam wadah `public class Program_Kasir_1c30`. Meski ada kata
 *   kunci `class`, program ini MASIH PROSEDURAL MURNI (belum membuat objek/OOP).
 * - Pencocokan Kode Barang menggunakan `if - else if - else` dengan method
 *   `.equals()` karena di Java operator `==` pada `String` hanya membandingkan
 *   alamat memori objek, bukan isi teksnya (berbeda dari `==` di C++!).
 * - Aturan 13 (Transisi Terminologi Menuju PBO):
 *   Variabel lokal seperti `nama1` atau `harga1` di sini masih berdiri sendiri
 *   secara prosedural; nanti di Seri 3a variabel semacam ini akan dibungkus
 *   menjadi *Atribut / Field* milik sebuah objek.
 *
 * 💡 STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS - ORACLE JAVA CONVENTIONS):
 * 1. Nama File & Class: PascalCase (lazimnya tanpa underscore, namun untuk proyek
 *                       modul kasus ini disepakati format Program_Kasir_1c30.java).
 *                       Nama `public class` WAJIB sama persis dengan nama file!
 * 2. Variabel & Method: camelCase (contoh: barangString, pilihanKode1, totalTagihan).
 * 3. Konstanta        : Menurut Oracle Java Code Conventions (Aturan 4.3), konstanta
 *                       lazimnya memakai UPPER_SNAKE_CASE (misal: MAX_ITEM). Namun
 *                       khusus variabel identitas template Aturan 12 (namaPengembang,
 *                       namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram),
 *                       penamaan sengaja dikompromikan ke camelCase agar seragam di
 *                       seluruh template tugas mahasiswa lintas bahasa.
 *
 * ⚠️ METODE EVALUASI (THE MISSING CODE METHOD - ATURAN 9):
 * Contoh program dosen hanya memuat 3 produk awal dengan 4 atribut teks
 * [Kode, Nama, Merk, Kategori] dan 1 atribut angka [Harga] tanpa atribut
 * tambahan (seperti ukuran, stok, maupun satuan produk), serta baru menyediakan
 * 2 slot keranjang statis (Slot 1 & Slot 2). Mahasiswa bertugas memperbesar
 * matriks inventaris, melengkapi atribut yang dihilangkan, menambah Slot 3
 * dengan akhiran NPM, serta mencetak identitas diri di Header & Footer.
 */

// Java otomatis mengimpor paket java.lang (berisi System dan String),
// jadi kita tidak perlu menulis `#include <iostream>` maupun `#include <string>` seperti di C++.
public class Program_Kasir_1c30 { // Wadah wajib sintaks Java (belum memakai objek/OOP; di C++ cukup `int main()`)

    // Method `main` adalah titik masuk utama eksekusi program (padanan `int main()` di C++).
    // Jika suatu saat perlu berhenti dengan kode error fatal, Java memakai `System.exit(1)`.
    public static void main(String[] args) {
        // ========================================================================
        // 1. IDENTITAS TEMPLATE & WATERMARKING (ATURAN 12)
        // ========================================================================
        // Kata kunci `final` adalah padanan `const` di C++ agar nilai variabel terkunci aman.
        // (Kompromi Aturan 12 vs 4.3: pakai camelCase sesuai nama template wajib).
        final String namaPengembang = "Rakhmat Dedi G";
        final String namaMahasiswa  = "Budi Santoso";
        final String npmMahasiswa   = "22081010099";
        final String kelasMahasiswa = "IF-26-PBO";
        final String versiProgram   = "Versi 1c30";

        // ========================================================================
        // 2. HEADER TERMINAL (AWAL EKSEKUSI)
        // ========================================================================
        // `System.out.println(...)` adalah padanan langsung dari `cout << ... << endl` di C++.
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR " + versiProgram);
        System.out.println("Modul Praktikum: Keranjang Belanja Multi-Item Statis & Subtotal");
        System.out.println("======================================================================");
        System.out.println("[IDENTITAS PENGEMBANG & MAHASISWA]");
        System.out.println("Pengembang : " + namaPengembang);
        System.out.println("Kelas      : " + kelasMahasiswa);
        System.out.println("NPM        : " + npmMahasiswa);
        System.out.println("Nama       : " + namaMahasiswa);
        System.out.println("======================================================================");

        // ========================================================================
        // 3. MASTER DATA INVENTARIS (MATRIKS 2-DIMENSI - 3 PRODUK CONTOH DOSEN)
        // ========================================================================
        // Matriks Teks: 3 baris produk x 4 kolom teks [Kode, Nama, Merk, Kategori]
        // Di Java, tipe array ditulis `String[][]` (ukurannya otomatis mengikuti isi kurung kurawal).
        String[][] barangString = {
            {"B001", "Beras Maknyuss", "Maknyuss", "Sembako"},
            {"B002", "Gula Pasir", "Gulaku", "Sembako"},
            {"B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"}
        };

        // Matriks Angka: 3 baris produk x 1 kolom angka [Harga Satuan dalam Rupiah]
        int[][] barangInt = {
            {75000},
            {18000},
            {28000}
        };

        // ========================================================================
        // 4. MENAMPILKAN DAFTAR PRODUK PILIHAN DI ETALASE
        // ========================================================================
        // Ditulis manual baris demi baris karena perulangan (for/while) baru masuk di Seri 1d.
        System.out.println("\nDAFTAR PRODUK PILIHAN DI ETALASE:");
        System.out.println("1. [" + barangString[0][0] + "] " + barangString[0][1]
                + " (" + barangString[0][2] + ") - Rp " + barangInt[0][0]);
        System.out.println("2. [" + barangString[1][0] + "] " + barangString[1][1]
                + " (" + barangString[1][2] + ") - Rp " + barangInt[1][0]);
        System.out.println("3. [" + barangString[2][0] + "] " + barangString[2][1]
                + " (" + barangString[2][2] + ") - Rp " + barangInt[2][0]);
        System.out.println("======================================================================");

        // ========================================================================
        // 5. TRANSAKSI BELANJA KONSUMEN (KERANJANG STATIS 2 SLOT)
        // ========================================================================
        System.out.println("\n[MEMULAI PENGISIAN KERANJANG BELANJA]");

        // ------------------------------------------------------------------------
        // --- SLOT BELANJA 1 ---
        // ------------------------------------------------------------------------
        String pilihanKode1 = "B001"; // Simulasi kasir memilih Kode B001 (Beras Maknyuss)
        int qty1 = 2;                 // Simulasi jumlah beli = 2

        // Variabel penampung data Slot 1 (selalu diinisialisasi awal agar aman dari galat kompilasi)
        String nama1 = "Barang Tidak Ditemukan";
        String merk1 = "-";
        int harga1 = 0;
        int subtotal1 = 0;

        // Pencocokan kode barang Slot 1 memakai rantai percabangan if-else if.
        // PENTING (Komparasi C++): Di Java, String dibandingkan dengan `.equals()`, bukan `==`!
        if (pilihanKode1.equals(barangString[0][0])) {
            nama1 = barangString[0][1];
            merk1 = barangString[0][2];
            harga1 = barangInt[0][0];
        } else if (pilihanKode1.equals(barangString[1][0])) {
            nama1 = barangString[1][1];
            merk1 = barangString[1][2];
            harga1 = barangInt[1][0];
        } else if (pilihanKode1.equals(barangString[2][0])) {
            nama1 = barangString[2][1];
            merk1 = barangString[2][2];
            harga1 = barangInt[2][0];
        } else {
            // Jalur pengaman defensif jika kode produk tidak terdaftar di katalog
            nama1 = "Barang Tidak Ditemukan";
            merk1 = "-";
            harga1 = 0;
        }

        // Hitung subtotal Slot 1 hanya jika kuantitas valid (> 0)
        if (qty1 > 0) {
            subtotal1 = qty1 * harga1;
        }

        System.out.println("--- Slot Belanja 1 Ditambahkan ---");
        System.out.println("Item      : [" + pilihanKode1 + "] " + nama1 + " (" + merk1 + ")");
        System.out.println("Harga     : Rp " + harga1);
        System.out.println("Kuantitas : " + qty1);
        System.out.println("Subtotal  : Rp " + subtotal1);

        // ------------------------------------------------------------------------
        // --- SLOT BELANJA 2 ---
        // ------------------------------------------------------------------------
        String pilihanKode2 = "B002"; // Simulasi kasir memilih Kode B002 (Gula Pasir)
        int qty2 = 3;                 // Simulasi jumlah beli = 3

        // Variabel penampung data Slot 2
        String nama2 = "Barang Tidak Ditemukan";
        String merk2 = "-";
        int harga2 = 0;
        int subtotal2 = 0;

        // Pencocokan kode barang Slot 2 (salinan logika yang sama untuk slot berbeda)
        if (pilihanKode2.equals(barangString[0][0])) {
            nama2 = barangString[0][1];
            merk2 = barangString[0][2];
            harga2 = barangInt[0][0];
        } else if (pilihanKode2.equals(barangString[1][0])) {
            nama2 = barangString[1][1];
            merk2 = barangString[1][2];
            harga2 = barangInt[1][0];
        } else if (pilihanKode2.equals(barangString[2][0])) {
            nama2 = barangString[2][1];
            merk2 = barangString[2][2];
            harga2 = barangInt[2][0];
        } else {
            nama2 = "Barang Tidak Ditemukan";
            merk2 = "-";
            harga2 = 0;
        }

        // Hitung subtotal Slot 2
        if (qty2 > 0) {
            subtotal2 = qty2 * harga2;
        }

        System.out.println("\n--- Slot Belanja 2 Ditambahkan ---");
        System.out.println("Item      : [" + pilihanKode2 + "] " + nama2 + " (" + merk2 + ")");
        System.out.println("Harga     : Rp " + harga2);
        System.out.println("Kuantitas : " + qty2);
        System.out.println("Subtotal  : Rp " + subtotal2);

        // ========================================================================
        // 6. AKUMULASI GRAND TOTAL BELANJA
        // ========================================================================
        int totalTagihan = subtotal1 + subtotal2;

        // ========================================================================
        // 7. CETAK STRUK BELANJA KASIR TERPADU
        // ========================================================================
        System.out.println("\n======================================================================");
        System.out.println("            STRUK TRANSAKSI BELANJA - WARUNG MAKMUR JAYA              ");
        System.out.println("======================================================================");
        System.out.println("Kasir : " + namaPengembang);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("1. " + nama1 + " (" + merk1 + ")");
        System.out.println("   " + qty1 + " x Rp " + harga1 + " = Rp " + subtotal1);
        System.out.println("2. " + nama2 + " (" + merk2 + ")");
        System.out.println("   " + qty2 + " x Rp " + harga2 + " = Rp " + subtotal2);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("TOTAL TAGIHAN KESELURUHAN : Rp " + totalTagihan);
        System.out.println("======================================================================");
        System.out.println("Terima kasih telah berbelanja di Warung Makmur Jaya!");

        // ========================================================================
        // 8. FOOTER TERMINAL (VERIFIKASI IDENTITAS AKHIR EKSEKUSI)
        // ========================================================================
        System.out.println("======================================================================");
        System.out.println("[VERIFIKASI TUGAS & IDENTITAS]");
        System.out.println("Versi Program             : " + versiProgram);
        System.out.println("Pengembang Template       : " + namaPengembang);
        System.out.println("Program diselesaikan oleh : " + namaMahasiswa);
        System.out.println("NPM                       : " + npmMahasiswa);
        System.out.println("Kelas                     : " + kelasMahasiswa);
        System.out.println("======================================================================");
        // Pada method `main` bertipe `void`, program otomatis selesai dengan exit code 0.
        // Jika terjadi kegagalan fatal, gunakan `System.exit(1);` (padanan `return 1;` di C++).
    }
}

/*
 ============================================================================
 📖 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI (PROGRAM FLOW):
    [Mulai main(String[] args)]
      ├──> Inisialisasi final String identitas Aturan 12 & cetak Header Terminal
      ├──> Inisialisasi matriks String[][] barangString dan int[][] barangInt
      ├──> Cetak etalase 3 produk contoh (75000, 18000, 28000)
      ├──> [Slot 1] Cocokkan kode "B001" via .equals() ──► subtotal1 = 2 * 75000 = 150000
      ├──> [Slot 2] Cocokkan kode "B002" via .equals() ──► subtotal2 = 3 * 18000 = 54000
      ├──> [Total] Akumulasi Grand Total: totalTagihan = 150000 + 54000 = 204000
      ├──> Cetak Struk Transaksi Belanja Warung Makmur Jaya
      ├──> Cetak Footer Verifikasi Tugas & Identitas (Aturan 12)
      └──> [Selesai normal dengan exit code 0]

 2. BEDAH MENDALAM PUSTAKA & KONSEP PERDANA (FIRST-INTRODUCTION DEEP-DIVE):
    - Paket Implisit `java.lang` (`System`, `String`):
      Berbeda dengan C++ yang mewajibkan `#include <iostream>` dan `#include <string>`,
      kompilator Java otomatis mengimpor seluruh isi `java.lang.*`. Objek `System.out`
      bertipe `PrintStream` yang mengirim teks ke terminal standar (`stdout`).
    - Mengapa Memakai `.equals()` alih-alih `==` untuk String di Java?
      Di Java, `String` adalah tipe referensi (objek di Heap JVM). Operator `==`
      hanya memeriksa apakah kedua variabel menunjuk ke *alamat objek yang sama*,
      sedangkan `.equals()` memeriksa karakter isi teksnya satu per satu (sepadan
      dengan operator `==` milik `std::string` di C++).
    - Mengapa Matriks `String[][]` Tidak Perlu Ukuran Eksplisit Saat Inisialisasi Literal?
      Di C++, ukuran array statis ditulis di tipe: `string barangString[3][4] = {...}`.
      Di Java, array adalah objek dinamis di heap sehingga cukup ditulis `String[][]`
      dan JVM otomatis mengalokasikan panjang 3 baris x 4 kolom dari blok `{...}`.
    - Alokasi Slot Statis vs Duplikasi Kode:
      Blok Slot 1 dan Slot 2 memiliki logika kembar. Jika toko melayani 10 slot,
      menyalin blok manual sangat rawan *human error*. Itulah alasan Seri 1d nanti
      memperkenalkan perulangan (`for`/`while`) dan Seri 2a memperkenalkan method
      prosedural (prinsip DRY - Don't Repeat Yourself).

 3. JEMBATAN PERBANDINGAN LINTAS BAHASA (BASELINE C++ - ATURAN 13):
    - Pembungkus `class`: C++, Kotlin, Python, dan Dart dapat langsung menulis `main()`
      di level atas, sedangkan Java & C# wajib membungkus `main()` di dalam `class`
      meski paradigmanya masih prosedural murni (belum membuat objek/instance).
    - Konstanta         : `const string` (C++) $\rightarrow$ `final String` (Java).
    - Perbandingan Teks : `pilihanKode1 == barangString[0][0]` (C++ / Kotlin / C#)
                          $\rightarrow$ `pilihanKode1.equals(barangString[0][0])` (Java).
    - Output Terminal   : `cout << ... << endl;` (C++) $\rightarrow$ `System.out.println(...);` (Java).

 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - **Memakai `==` pada `String` di Java**:
      Kondisi `pilihanKode1 == "B001"` bisa bernilai `false` jika teks berasal dari
      input atau hasil penggabungan string baru (karena alamat memorinya berbeda).
    - **Nama `public class` Berbeda dengan Nama File**:
      Jika nama file `Program_Kasir_1c30.java`, tetapi ditulis `public class Kasir`,
      kompilator `javac` langsung menolak kompilasi.
    - **Tertukar Variabel Antar Slot (Cross-Slot Bug)**:
      Salah mengetik `subtotal2 = qty2 * harga1;` saat menyalin kode Slot 1 ke Slot 2.
    - **Lupa Memberi Nilai Awal Variabel Lokal**:
      Di Java, variabel lokal tanpa nilai awal akan ditolak kompilator (*variable
      might not have been initialized*), berbeda dari C++ yang membiarkannya berisi
      nilai sampah memori.
 ============================================================================
*/
