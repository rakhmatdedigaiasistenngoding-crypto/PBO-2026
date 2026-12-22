/**
 * ============================================================================
 * PROGRAM KASIR WARUNG "MAKMUR JAYA" - VERSI 1C12
 * ============================================================================
 * Nama Program   : Program_Kasir_1c12.ts
 * Versi Program  : Versi 1c12 (Normalisasi Huruf / Case-Insensitive Normalization)
 * Paradigma      : Prosedural / Modular (TANPA Loop & TANPA Class OOP)
 * Target UI      : React Enterprise (Web) / Next.js POS / Electron
 *
 * Evolusi dari Versi Sebelumnya (1c11 -> 1c12):
 * - Pada Versi 1c11, pencocokan kode SKU bersifat kaku (case-sensitive),
 *   sehingga input "b002" gagal menemukan produk "B002".
 * - Pada Versi 1c12, program menerapkan Normalisasi Teks (String Case
 *   Normalization) dengan mengubah seluruh huruf input menjadi KAPITAL
 *   (Uppercase) lewat `.toUpperCase()` sebelum dievaluasi pada rantai
 *   percabangan `if - else if - else`.
 *
 * Aturan Missing Code (Contoh Dosen Terbatas):
 * - Hanya mendemonstrasikan 3 produk awal (B001, B002, B003) dengan atribut
 *   dasar (Kode, Nama, Merk, Kategori, Harga) tanpa atribut unit kemasan/ukuran
 *   maupun jumlah stok agar dilengkapi mahasiswa pada tugas praktikum.
 *
 * Naming Conventions (Standar Penamaan Internasional TypeScript - Aturan 4.3):
 * - Mengacu pada **TypeScript / Airbnb & MDN JavaScript Style Guide**:
 *   1. `UPPER_SNAKE_CASE` dipakai untuk konstanta konfigurasi statis
 *      (contoh: `JUMLAH_BARANG`, `KOLOM_TEKS`, `KOLOM_ANGKA`).
 *   2. `camelCase` dipakai untuk variabel lokal, parameter bertipe ketat, dan
 *      fungsi prosedural (contoh: `barangTeks`, `inputKasir`, `kodeNormal`,
 *      `normalisasiUppercase`, `tampilkanHeader`).
 * - Catatan Kompromi Template Aturan 12 vs Aturan 4.3:
 *   Lima variabel identitas template (`namaPengembang`, `namaMahasiswa`,
 *   `npmMahasiswa`, `kelasMahasiswa`, `versiProgram`) dideklarasikan sebagai
 *   `const` bertipe `string` namun tetap memakai `camelCase` demi keseragaman
 *   template watermarking lintas 9 bahasa pemrograman.
 *
 * Catatan Paradigma & Komparasi C++ (Aturan 2 & Aturan 13):
 * - Seperti C++, TypeScript di Node.js tidak memaksa pembuatan class pembungkus;
 *   alur eksekusi dibungkus rapi dalam fungsi asinkron `main()` agar manajemen
 *   stream I/O (`readline`) tertib saat sukses maupun gagal.
 * - `console.log()` dan `process.stdout.write()` adalah padanan dari
 *   `std::cout <<` di C++, sedangkan `.toUpperCase()` menggantikan kombinasi
 *   `std::transform` + `std::toupper` di C++.
 * - Istilah saat ini masih "Variabel" dan "Fungsi/Prosedur" (prosedural),
 *   yang kelak bertransformasi menjadi "Atribut/Field" dan "Method" pada
 *   materi PBO murni (mulai Versi 3a).
 * ============================================================================
 */

import * as readline from "node:readline"; // Modul bawaan Node.js untuk membaca input baris dari stdin secara asinkron

// Referensi interface readline tingkat modul agar dapat ditutup rapi baik di finally maupun catch()
let rl: readline.Interface | null = null;

/**
 * Fungsi pembantu untuk menormalisasi seluruh huruf string menjadi KAPITAL.
 * Berbeda dengan `std::string` C++ yang mutable, `string` di TypeScript bersifat
 * immutable sehingga `.toUpperCase()` selalu mengembalikan string baru.
 */
function normalisasiUppercase(teksAsli: string): string {
    return teksAsli.toUpperCase();
}

/**
 * Prosedur untuk mencetak Header identitas & judul aplikasi (Aturan 12).
 */
function tampilkanHeader(
    versiProgram: string,
    kelasMahasiswa: string,
    npmMahasiswa: string,
    namaMahasiswa: string,
    namaPengembang: string
): void {
    console.log("======================================================================");
    console.log(`WARUNG MAKMUR JAYA - SISTEM KASIR ${normalisasiUppercase(versiProgram)}`);
    console.log("Modul Praktikum : Normalisasi Huruf (Case-Insensitive Normalization)");
    console.log(`Pengembang Modul: ${namaPengembang}`);
    console.log("======================================================================");
    console.log("[IDENTITAS MAHASISWA]");
    console.log(`Kelas : ${kelasMahasiswa}`);
    console.log(`NPM   : ${npmMahasiswa}`);
    console.log(`Nama  : ${namaMahasiswa}`);
    console.log("======================================================================\n");
}

/**
 * Prosedur untuk mencetak katalog 3 produk contoh secara manual (tanpa loop).
 */
function tampilkanKatalog(
    barangTeks: readonly (readonly string[])[],
    barangAngka: readonly (readonly number[])[]
): void {
    // Tag header menggunakan [TYPESCRIPT] sesuai templat [BAHASA] pada soal
    console.log("=== [TYPESCRIPT] DATA BARANG WARUNG MAKMUR JAYA ===");
    // Akses indeks baris 0..2 secara eksplisit sesuai batasan tanpa perulangan
    console.log(`1. [${barangTeks[0][0]}] ${barangTeks[0][1]} (${barangTeks[0][2]}) - Rp ${barangAngka[0][0]}`);
    console.log(`2. [${barangTeks[1][0]}] ${barangTeks[1][1]} (${barangTeks[1][2]}) - Rp ${barangAngka[1][0]}`);
    console.log(`3. [${barangTeks[2][0]}] ${barangTeks[2][1]} (${barangTeks[2][2]}) - Rp ${barangAngka[2][0]}`);
    console.log("======================================================================\n");
}

/**
 * Fungsi pembantu untuk membaca satu baris stdin via event `line` dan `close`.
 * Mengembalikan `null` apabila stdin langsung EOF (0 byte) agar tidak melempar AbortError.
 */
function bacaBarisStdin(rlInterface: readline.Interface): Promise<string | null> {
    return new Promise<string | null>((resolve) => {
        let sudahSelesai: boolean = false;

        const onLine = (baris: string): void => {
            if (!sudahSelesai) {
                sudahSelesai = true;
                rlInterface.removeListener("close", onClose);
                resolve(baris);
            }
        };

        const onClose = (): void => {
            if (!sudahSelesai) {
                sudahSelesai = true;
                rlInterface.removeListener("line", onLine);
                resolve(null);
            }
        };

        rlInterface.once("line", onLine);
        rlInterface.once("close", onClose);
    });
}

/**
 * Prosedur untuk mencocokkan kode hasil normalisasi via rantai if - else if - else.
 */
function prosesPencarianBarang(
    kodeNormal: string,
    barangTeks: readonly (readonly string[])[],
    barangAngka: readonly (readonly number[])[]
): void {
    console.log("----------------------------------------------------------------------");

    // Gunakan strict equality (===) agar tidak terjadi konversi tipe otomatis
    if (kodeNormal === barangTeks[0][0]) {
        console.log("STATUS: Barang Ditemukan!");
        console.log("RINCIAN PRODUK:");
        console.log(`- Kode     : ${barangTeks[0][0]}`);
        console.log(`- Nama     : ${barangTeks[0][1]} (${barangTeks[0][2]})`);
        console.log(`- Kategori : ${barangTeks[0][3]}`);
        console.log(`- Harga    : Rp ${barangAngka[0][0]}`);
    } else if (kodeNormal === barangTeks[1][0]) {
        console.log("STATUS: Barang Ditemukan!");
        console.log("RINCIAN PRODUK:");
        console.log(`- Kode     : ${barangTeks[1][0]}`);
        console.log(`- Nama     : ${barangTeks[1][1]} (${barangTeks[1][2]})`);
        console.log(`- Kategori : ${barangTeks[1][3]}`);
        console.log(`- Harga    : Rp ${barangAngka[1][0]}`);
    } else if (kodeNormal === barangTeks[2][0]) {
        console.log("STATUS: Barang Ditemukan!");
        console.log("RINCIAN PRODUK:");
        console.log(`- Kode     : ${barangTeks[2][0]}`);
        console.log(`- Nama     : ${barangTeks[2][1]} (${barangTeks[2][2]})`);
        console.log(`- Kategori : ${barangTeks[2][3]}`);
        console.log(`- Harga    : Rp ${barangAngka[2][0]}`);
    } else {
        console.log("STATUS: [GAGAL] Barang TIDAK Ditemukan!");
        console.log(`Pesan : Kode '${kodeNormal}' tidak terdaftar di sistem warung!`);
    }
}

/**
 * Prosedur untuk mencetak Footer verifikasi identitas di akhir eksekusi (Aturan 12).
 */
function tampilkanFooter(
    namaMahasiswa: string,
    npmMahasiswa: string,
    kelasMahasiswa: string,
    namaPengembang: string,
    versiProgram: string
): void {
    console.log("======================================================================");
    console.log("[VERIFIKASI TUGAS MAHASISWA]");
    console.log(`Program diselesaikan oleh : ${namaMahasiswa}`);
    console.log(`NPM                       : ${npmMahasiswa}`);
    console.log(`Kelas                     : ${kelasMahasiswa}`);
    console.log(`Template Modul Oleh       : ${namaPengembang} (${versiProgram})`);
    console.log("======================================================================");
}

async function main(): Promise<void> {
    // 1. Variabel Identitas Template Wajib (Aturan 12)
    const namaPengembang: string = "Rakhmat Dedi G";
    const namaMahasiswa: string  = "Budi Santoso";
    const npmMahasiswa: string   = "22081010099";
    const kelasMahasiswa: string = "IF-26-PBO";
    const versiProgram: string   = "Versi 1c12";

    // 2. Deklarasi dimensi matriks inventaris contoh dosen (3 item, tanpa unit/stok)
    const JUMLAH_BARANG: number = 3;
    const KOLOM_TEKS: number    = 4; // Kolom: [0] Kode, [1] Nama, [2] Merk, [3] Kategori
    const KOLOM_ANGKA: number   = 1; // Kolom: [0] Harga

    // Matriks 2D data tekstual produk (bertipe ketat string[][])
    const barangTeks: string[][] = [
        ["B001", "Beras Maknyuss", "Maknyuss", "Sembako"],
        ["B002", "Gula Pasir", "Gulaku", "Sembako"],
        ["B003", "Telur Ayam (Kiloan)", "(Tanpa Merk)", "Sembako"]
    ];

    // Matriks 2D data numerik harga produk (bertipe ketat number[][])
    const barangAngka: number[][] = [
        [75000],
        [18000],
        [28000]
    ];

    if (
        barangTeks.length !== JUMLAH_BARANG ||
        barangTeks[0].length !== KOLOM_TEKS ||
        barangAngka[0].length !== KOLOM_ANGKA
    ) {
        throw new Error("Dimensi matriks inventaris tidak sesuai konstanta konfigurasi.");
    }

    rl = readline.createInterface({
        input: process.stdin,
        crlfDelay: Infinity
    });

    try {
        // 3. Cetak Header Identitas dan Daftar Katalog Produk
        tampilkanHeader(
            versiProgram,
            kelasMahasiswa,
            npmMahasiswa,
            namaMahasiswa,
            namaPengembang
        );
        tampilkanKatalog(barangTeks, barangAngka);

        // 4. Pembacaan Input Kode SKU dengan perlindungan EOF / stream kosong
        process.stdout.write("INPUT KODE BARANG : ");
        const rawInput: string | null = await bacaBarisStdin(rl);
        let inputKasir: string;
        if (rawInput === null) {
            // Jika eksekusi non-interaktif (stdin kosong / EOF), jangan crash atau hang
            inputKasir = "";
            console.log("(Tidak ada input / EOF)");
        } else if (rawInput.endsWith("\r")) {
            // Bersihkan carriage return ('\r') jika masih tersisa pada input CRLF
            inputKasir = rawInput.slice(0, -1);
        } else {
            inputKasir = rawInput;
        }

        // 5. Tahap Normalisasi Teks ke Huruf Kapital (Case-Insensitive Normalization)
        const kodeNormal: string = normalisasiUppercase(inputKasir);
        console.log(`HASIL NORMALISASI : ${kodeNormal} (Otomatis dikonversi ke Uppercase)`);

        // 6. Pencocokan Kode Ternormalisasi ke Rantai Percabangan if - else if - else
        prosesPencarianBarang(kodeNormal, barangTeks, barangAngka);

        // 7. Cetak Footer Verifikasi Identitas di Akhir Program
        tampilkanFooter(
            namaMahasiswa,
            npmMahasiswa,
            kelasMahasiswa,
            namaPengembang,
            versiProgram
        );
    } finally {
        // Pastikan handle stdin ditutup bersih agar event loop Node.js segera selesai
        rl?.close();
        rl = null;
    }
}

main().catch((error: unknown): void => {
    rl?.close();
    rl = null;
    const pesanError: string = error instanceof Error ? error.message : String(error);
    console.error(`[ERROR FATAL] ${pesanError}`);
    process.exitCode = 1;
});

/**
 * ============================================================================
 * LAMPIRAN CATATAN TEKNIS & DEEP-DIVE APPENDIX (ATURAN 15 & ATURAN 21)
 * ============================================================================
 *
 * 1. RANGKUMAN ALUR EKSEKUSI PROGRAM:
 *    [Mulai `main()`]
 *       |-> Inisialisasi identitas Aturan 12 & matriks 2D (`barangTeks`, `barangAngka`)
 *       |-> `tampilkanHeader(...)` -> cetak judul Warung Makmur Jaya + identitas
 *       |-> `tampilkanKatalog(...)` -> cetak 3 barang contoh (B001, B002, B003)
 *       |-> Baca `rawInput` via `readline` (`line` / `close` untuk deteksi EOF)
 *       |-> `kodeNormal = normalisasiUppercase(inputKasir)` -> `.toUpperCase()`
 *       |-> `prosesPencarianBarang(...)` -> cek `if - else if - else` pada `kodeNormal`
 *       |-> `tampilkanFooter(...)` -> cetak verifikasi penutup
 *    [Selesai: `finally` menutup `rl`; bila error fatal `catch()` set `exitCode = 1`]
 *
 * 2. DEEP-DIVE PUSTAKA PERDANA & MEKANISME MEMORI (ATURAN 21):
 *    - `node:readline` (`readline.createInterface`):
 *      Node.js berjalan dengan model I/O non-blocking berbasis event loop.
 *      Membaca baris terminal dilakukan lewat `readline.Interface` yang memancarkan
 *      event `"line"` ketika baris tersedia dan `"close"` ketika stream mencapai EOF.
 *      Penutupan via `rl.close()` di blok `finally` dan `.catch()` mencegah
 *      resource handle stdin menggantung setelah program selesai.
 *    - Type Annotations (`string[][]`, `number[][]`, `string | null`):
 *      TypeScript memverifikasi tipe data secara statis saat kompilasi/eksekusi
 *      `tsx`, mirip static typing pada C++, sebelum kode dijalankan oleh V8.
 *    - Immutability `string` di TypeScript/JavaScript vs C++:
 *      Nilai `string` bersifat *immutable*; pemanggilan `.toUpperCase()` selalu
 *      menghasilkan string baru tanpa memodifikasi `inputKasir` asli, berbeda dari
 *      `std::string` C++ yang dapat diubah di tempat melalui `std::transform`.
 *
 * 3. KOMPARASI SINTAKS LINTAS BAHASA (ATURAN 13):
 *    - C++        : `std::cout << ...` & `std::transform(..., std::toupper)`
 *    - TypeScript : `console.log(...)` / `process.stdout.write(...)` & `.toUpperCase()`
 *    - JavaScript : `console.log(...)` (tanpa anotasi tipe statis) & `.toUpperCase()`
 *    - Java/Dart  : `System.out.println` / `print` & `.toUpperCase()`
 *    - C#         : `Console.WriteLine(...)` & `.ToUpper()`
 *    - Python     : `print(...)` & `.upper()`
 *    - PHP        : `echo ...` & `strtoupper($teks)`
 *    - Kotlin     : `println(...)` & `.uppercase()`
 *
 * 4. POTENSI KESALAHAN PEMULA (COMMON PITFALLS):
 *    - Lupa memanggil `rl.close()`, sehingga Node.js tetap hidup/hang menunggu
 *      input terminal meskipun seluruh baris kode sudah selesai dijalankan.
 *    - Memakai `==` alih-alih `===`, yang berisiko memicu konversi tipe diam-diam
 *      (type coercion) di runtime JavaScript.
 *    - Tidak menangani kondisi `close`/EOF saat program diuji melalui pipeline
 *      otomatis dengan `stdin` kosong.
 * ============================================================================
 */
