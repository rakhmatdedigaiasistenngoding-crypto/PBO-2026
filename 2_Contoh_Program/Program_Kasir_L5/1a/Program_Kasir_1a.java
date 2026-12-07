/**
 * ============================================================================
 * Nama Program : Program Kasir Warung Makmur Jaya
 * Versi        : Versi 1a (Prototype Variabel Tunggal Sekuensial)
 * Bahasa       : Java (OpenJDK 21 LTS)
 * Target UI    : JavaFX (Aplikasi Kasir Desktop Enterprise)
 * ============================================================================
 *
 * DESKRIPSI VERSI 1A:
 * Ini adalah titik start paling dasar (level 0 menuju PBO) untuk belajar
 * bagaimana komputer menyimpan dan menampilkan data menggunakan variabel
 * tunggal secara sekuensial (berurutan dari atas ke bawah).
 * - Belum ada Array / ArrayList.
 * - Belum ada Percabangan (if / switch).
 * - Belum ada Perulangan (for / while / do-while).
 * - Belum ada method tambahan, File I/O, maupun Class model OOP.
 *
 * ATURAN 4.3 - STANDAR PENAMAAN INTERNASIONAL (NAMING CONVENTIONS JAVA):
 * Mengacu pada Oracle Java Code Conventions & Google Java Style Guide:
 * 1. PascalCase       : Wajib dipakai untuk nama Class (contoh:
 *                       `Program_Kasir_1a`, dan nanti `Barang` di Versi 3a).
 *                       Di Java, nama `public class` HARUS sama persis dengan
 *                       nama file `.java`-nya.
 * 2. camelCase        : Dipakai untuk variabel lokal, parameter, dan nama
 *                       method (contoh: `main`, `nama1`, `harga1`, `merk2`).
 * 3. UPPER_SNAKE_CASE : Standar resmi Java untuk konstanta `static final`
 *                       (contoh: `MAX_ITEM`, `PAJAK_PPN`).
 *
 * CATATAN KOMPROMI PENAMAAN KONSTANTA TEMPLATE (ATURAN 12 vs ATURAN 4.3):
 * Secara murni menurut konvensi Java, konstanta (`final`) lazim ditulis dengan
 * UPPER_SNAKE_CASE (misal: `NAMA_PENGEMBANG`). Namun, pada program ini
 * variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 * `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) sengaja ditulis memakai
 * `camelCase` sebagai kompromi agar selaras dan konsisten dengan Aturan 12
 * lintas seluruh bahasa pemrograman (C++, Java, Python, JS, TS, PHP, C#,
 * Kotlin, dan Dart).
 *
 * ATURAN 13 - KOMPARASI C++ & TRANSISI TERMINOLOGI MENUJU PBO:
 * - Pembungkus Class vs Prosedural Bebas: Berbeda dengan C++ yang bisa
 *   langsung menulis fungsi `int main()` di luar class, sintaks Java
 *   MEMAKSA seluruh kode dibungkus di dalam `public class Program_Kasir_1a`
 *   sejak baris pertama, meskipun di Versi 1a ini logikanya masih murni
 *   prosedural/sekuensial (belum membuat objek/instansiasi OOP).
 * - Output Terminal: `System.out.println(...)` adalah padanan langsung dari
 *   `cout << ... << "\n"` di C++. Penggabungan teks memakai operator `+`,
 *   bukan `<<`.
 * - Tipe Data: Sama seperti C++, Java bersifat statically-typed (`String` dan
 *   `int` wajib ditulis di awal). Bedanya, `String` di Java diawali huruf
 *   kapital `S` karena merupakan class bawaan `java.lang.String`.
 * - Variabel vs Atribut: Pada Versi 1a ini, `nama1`, `harga1`, dsb masih
 *   berstatus "Variabel" lokal karena berada di dalam `main()`. Nanti di
 *   Versi 3a (PBO), data tersebut dipindah ke luar `main()` menjadi "Atribut"
 *   (Field) milik sebuah Class produk.
 * - Fungsi vs Method: Karena berada di dalam class, `main()` di Java resmi
 *   disebut "Method", berbeda dengan `int main()` di C++ yang berupa fungsi
 *   prosedural bebas.
 *
 * ATURAN 9 - METODE EVALUASI (THE MISSING CODE METHOD):
 * Program contoh dosen ini sengaja dibatasi hanya memuat 3 barang contoh
 * (Beras Ramos, Minyak Goreng, Mie Instan) dengan 4 atribut inti per barang
 * (`nama`, `merk`, `kategori`, `harga`). Atribut pelengkap seperti satuan,
 * stok, dan ukuran sengaja DIHILANGKAN agar mahasiswa berlatih menganalisis
 * kebutuhan data, memilih tipe data yang tepat, serta melengkapinya dengan
 * penamaan variabel unik berakhiran NPM pada tugas mandiri.
 */

// Catatan First-Introduction (Aturan 21): Di Java, paket `java.lang` (yang
// berisi `System` dan `String`) otomatis di-import oleh compiler, sehingga kita
// tidak perlu menulis `import java.lang.*;` seperti `#include <iostream>` di C++.

public class Program_Kasir_1a { // Aturan wajib Java: nama public class harus identik dengan nama file `Program_Kasir_1a.java`

    // Titik masuk utama (entry point) program Java; JVM selalu mencari method `main` dengan signature persis seperti ini
    public static void main(String[] args) {
        // ====================================================================
        // 1. KONSTANTA TEMPLATE IDENTITAS (ATURAN 12: WATERMARKING HEADER & FOOTER)
        // ====================================================================
        // Kata kunci `final` di Java setara dengan `const` di C++: nilai variabel dikunci (read-only) setelah diisi.
        final String namaPengembang = "Rakhmat Dedi G"; // Identitas pengembang template/baseline dosen
        final String namaMahasiswa  = "Budi Santoso";   // Template nama lengkap mahasiswa (wajib diganti saat tugas)
        final String npmMahasiswa   = "22081010099";    // Template NPM mahasiswa sebagai penanda keaslian karya
        final String kelasMahasiswa = "IF-26-PBO";      // Template kelas praktikum mahasiswa
        final String versiProgram   = "Versi 1a";       // Label versi program yang sedang dieksekusi

        // ====================================================================
        // 2. DEKLARASI & INISIALISASI DATA BARANG (VARIABEL TUNGGAL SEKUENSIAL)
        // ====================================================================
        // Karena belum memakai Array maupun Class OOP, setiap data barang harus
        // disiapkan satu per satu seperti mengisi laci terpisah di memori RAM.

        // --- Barang 1: Beras Ramos ---
        String nama1     = "Beras Ramos"; // `String` (S kapital) menyimpan teks; padanan `std::string` di C++
        String merk1     = "Maknyuss";    // Menyimpan teks merk dagang produk ke-1
        String kategori1 = "Sembako";     // Menyimpan kategori produk ke-1
        int    harga1    = 75000;         // Tipe primitif `int` (32-bit) untuk harga rupiah bulat (Rp 75.000)

        // --- Barang 2: Minyak Goreng ---
        String nama2     = "Minyak Goreng"; // Variabel mandiri terpisah untuk nama produk ke-2
        String merk2     = "Bimoli";        // Merk dagang produk ke-2
        String kategori2 = "Sembako";       // Kategori produk ke-2
        int    harga2    = 18000;           // Harga produk ke-2 dalam satuan rupiah (Rp 18.000)

        // --- Barang 3: Mie Instan ---
        String nama3     = "Mie Instan"; // Variabel mandiri terpisah untuk nama produk ke-3
        String merk3     = "Indomie";    // Merk dagang produk ke-3
        String kategori3 = "Makanan";    // Kategori produk ke-3
        int    harga3    = 3000;         // Harga produk ke-3 dalam satuan rupiah (Rp 3.000)

        // [Catatan Missing Code]: Variabel satuan, stok, dan ukuran sengaja belum
        // dibuat di contoh dosen agar menjadi tantangan analisis bagi mahasiswa.

        // ====================================================================
        // 3. CETAK HEADER TERMINAL (IDENTITAS & WATERMARK AWAL)
        // ====================================================================
        // `System.out.println()` mencetak teks lalu otomatis pindah baris (padanan `cout << ... << "\n"` di C++).
        // Operator `+` menyambung teks dan nilai variabel menjadi satu rangkaian String utuh.
        System.out.println("======================================================================");
        System.out.println("WARUNG MAKMUR JAYA - SISTEM KASIR (" + versiProgram + ")");
        System.out.println("Modul Praktikum : Variabel Tunggal Sekuensial Primitif [Java]");
        System.out.println("Pengembang      : " + namaPengembang);
        System.out.println("----------------------------------------------------------------------");
        System.out.println("[IDENTITAS MAHASISWA]");
        System.out.println("Nama  : " + namaMahasiswa);
        System.out.println("NPM   : " + npmMahasiswa);
        System.out.println("Kelas : " + kelasMahasiswa);
        System.out.println("======================================================================");
        System.out.println(); // Mencetak 1 baris kosong sebagai pemisah visual sebelum daftar barang

        // ====================================================================
        // 4. CETAK DAFTAR DATA BARANG SECARA SEKUENSIAL (TANPA LOOP)
        // ====================================================================
        // Karena belum belajar perulangan (for/while), tiap barang dicetak manual satu per satu.
        System.out.println("=== [Java] DATA BARANG WARUNG MAKMUR JAYA ===");
        System.out.println();

        // Cetak Barang 1
        System.out.println("1. " + nama1 + " (" + merk1 + ")");
        System.out.println("   Kategori : " + kategori1);
        System.out.println("   Harga    : Rp " + harga1);
        System.out.println();

        // Cetak Barang 2
        System.out.println("2. " + nama2 + " (" + merk2 + ")");
        System.out.println("   Kategori : " + kategori2);
        System.out.println("   Harga    : Rp " + harga2);
        System.out.println();

        // Cetak Barang 3
        System.out.println("3. " + nama3 + " (" + merk3 + ")");
        System.out.println("   Kategori : " + kategori3);
        System.out.println("   Harga    : Rp " + harga3);
        System.out.println();

        // ====================================================================
        // 5. CETAK FOOTER TERMINAL (VERIFIKASI & PENUTUP)
        // ====================================================================
        System.out.println("======================================================================");
        System.out.println("[VERIFIKASI IDENTITAS & RINGKASAN PROGRAM]");
        System.out.println("Versi Program             : " + versiProgram);
        System.out.println("Pengembang Template       : " + namaPengembang);
        System.out.println("Diselesaikan oleh (Mhs)   : " + namaMahasiswa);
        System.out.println("NPM                       : " + npmMahasiswa);
        System.out.println("Kelas                     : " + kelasMahasiswa);
        System.out.println("======================================================================");

        // Method `main` bertipe `void`, sehingga saat mencapai kurung kurawal tutup `}`,
        // JVM otomatis keluar dengan exit code 0 (sukses). Jika terjadi error fatal di versi
        // lanjut, Java menggunakan `System.exit(1);` sebagai sinyal gagal ke OS.
    }
}

/*
 ============================================================================
 FOOTER CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 ============================================================================

 1. RANGKUMAN ALUR EKSEKUSI PROGRAM (PROGRAM FLOW):
    ([MULAI])
       |
       v
    [JVM memuat class Program_Kasir_1a dan memanggil public static void main(String[] args)]
       |
       v
    {{Siapkan konstanta final identitas Aturan 12:
      namaPengembang, namaMahasiswa, npmMahasiswa, kelasMahasiswa, versiProgram}}
       |
       v
    {{Alokasi memori & inisialisasi 3 set variabel tunggal sekuensial:
      Barang 1 (nama1..harga1), Barang 2 (nama2..harga2), Barang 3 (nama3..harga3)}}
       |
       v
    [/Cetak Header Program & Identitas Mahasiswa ke terminal via System.out.println/]
       |
       v
    [/Cetak rincian Barang 1, Barang 2, dan Barang 3 secara berurutan/]
       |
       v
    [/Cetak Footer Verifikasi Identitas & Ringkasan Program/]
       |
       v
    [Method main selesai -> JVM mengembalikan exit code 0 ke Sistem Operasi]
       |
       v
    ([SELESAI])

 2. CATATAN TEKNIS, FIRST-INTRODUCTION DEEP-DIVE & PEMBEDA BAHASA:
    - Anatomi `public static void main(String[] args)`:
      1) `public`: Dapat diakses oleh JVM (Java Virtual Machine) dari luar package.
      2) `static`: Method dapat dijalankan langsung tanpa perlu membuat objek (`new`) dulu.
      3) `void`: Method tidak mengembalikan nilai seperti `return 0;` di C++.
      4) `String[] args`: Array argumen baris perintah (command-line arguments).
      Untuk menghentikan program dengan kode error pada skenario fatal (misal file
      hilang di Versi 2b), Java menyediakan `System.exit(1);`.
    - `System.out.println()` & Auto-Import `java.lang`:
      `System` adalah class final di paket `java.lang` (otomatis tersedia tanpa
      `import`). `out` adalah objek `PrintStream` statis yang terhubung ke stdout
      terminal, sedangkan `println()` mencetak teks dan menambahkan newline.
      Berbeda dengan `cout <<` di C++ yang bertumpu pada operator overloading,
      Java menggunakan method `.println()` dengan operator `+` untuk menggabungkan
      String.
    - `String` (Immutable Reference) vs `int` (Primitive 32-bit):
      Tipe `int` di Java selalu berukuran tepat 32-bit bertanda di semua OS
      (berbeda dengan C++ yang ukuran `int`-nya bergantung arsitektur compiler).
      Sementara `String` bukan tipe primitif, melainkan objek immutable (isinya
      tidak dapat diubah di tempat; setiap operasi `+` membuat objek String baru
      di String Pool / Heap JVM).
    - Proses Kompilasi Bytecode (Write Once, Run Anywhere):
      Perintah `javac Program_Kasir_1a.java` mengompilasi kode sumber menjadi
      bytecode `.class` (`Program_Kasir_1a.class`), bukan mesin biner `.exe`
      seperti C++. Selanjutnya perintah `java Program_Kasir_1a` menjalankan
      bytecode tersebut di atas JVM.
    - Kompromi Penamaan `final String` (Aturan 12 vs Aturan 4.3):
      Konstanta statis Java lazim memakai `UPPER_SNAKE_CASE`. Lima konstanta
      identitas di sini tetap memakai `camelCase` (`namaPengembang`, dst.) agar
      konsisten dengan template Aturan 12 di seluruh 9 bahasa.

 3. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
    - Nama file tidak sama persis dengan nama `public class`: Jika nama file
      diubah menjadi `Program_Kasir_1a_22081010099.java`, maka deklarasi class
      WAJIB ikut diubah menjadi `public class Program_Kasir_1a_22081010099`.
    - Menulis `string` huruf kecil (kebiasaan dari C++/C#): Di Java wajib huruf
      kapital `String`, jika tidak akan memicu `error: cannot find symbol`.
    - Menjalankan `java Program_Kasir_1a.class` (menyertakan `.class`): Perintah
      eksekusi yang benar adalah `java Program_Kasir_1a` (nama class-nya saja).
    - Lupa titik koma (`;`) atau tertukar kutip tunggal `'...'` (khusus 1 `char`)
      dengan kutip ganda `"..."` (khusus `String`).
    - Salah menjumlahkan angka di dalam `println`: `"Harga: " + 1000 + 2000`
      akan menghasilkan `"Harga: 10002000"` karena evaluasi `+` dari kiri ke kanan
      bersifat concatenation; gunakan tanda kurung jika ingin menjumlahkan angka.
 ============================================================================
*/
