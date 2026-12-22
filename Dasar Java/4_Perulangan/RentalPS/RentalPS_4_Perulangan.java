import java.util.Scanner;

public class RentalPS_4_Perulangan {
    public static void main(String[] args) {
        /*
         * ====================================================================================
         * STUDI KASUS 2: SISTEM BILLING RENTAL PS "BOCIL KEMATIAN" (BAB 4: PERULANGAN & ARRAY)
         * ====================================================================================
         * 
         * Referensi Materi: Array (Larik), Perulangan (For, While, Do-While).
         * Relevansi: 
         * Dalam mengelola rental PS, penjaga rental perlu mencatat banyak bilik/TV
         * yang disewa secara bersamaan. Penggunaan Array memudahkan penyimpanan data 
         * dari banyak penyewa tanpa harus membuat variabel manual (misal: penyewa1, penyewa2).
         * 
         * Alasan Penggunaan:
         * 1. Array: Menyimpan kumpulan data nama penyewa, durasi, jenis mesin, dan total tagihan.
         * 2. For Loop: Digunakan untuk mendata (input) setiap penyewa berdasarkan jumlah 
         *    TV/konsol yang sedang aktif.
         * 3. While Loop: Digunakan secara ketat untuk memvalidasi inputan (mencegah error).
         * 4. Do-While Loop: Memungkinkan sistem untuk mereset/melakukan shift baru setelah
         *    semua data tagihan sesi saat ini selesai diproses.
         * ====================================================================================
         */

        Scanner input = new Scanner(System.in);
        String lanjutSesi; // Penentu pengulangan aplikasi (do-while utama)

        System.out.println("=============================================");
        System.out.println("   SISTEM BILLING RENTAL PS BOCIL KEMATIAN   ");
        System.out.println("=============================================");

        // Do-While Loop Utama: Mengulang sistem secara keseluruhan
        do {
            int jumlahPenyewa = 0;
            boolean isInputValid = false;

            /*
             * Fungsi & Tujuan: Menggunakan While untuk memastikan user tidak memasukkan huruf
             * ke dalam tipe data integer yang dapat menyebabkan program crash.
             */
            while (!isInputValid) {
                System.out.print("\nBerapa jumlah TV/Konsol yang sedang disewa saat ini? : ");
                if (input.hasNextInt()) {
                    jumlahPenyewa = input.nextInt();
                    if (jumlahPenyewa > 0 && jumlahPenyewa <= 10) { // Asumsi maksimal 10 TV
                        isInputValid = true;
                    } else {
                        System.out.println("Error: Jumlah penyewa harus 1 - 10!");
                    }
                } else {
                    System.out.println("Error: Anda harus memasukkan angka (1-10)!");
                    input.next(); // Buang input salah dari scanner
                }
            }
            input.nextLine(); // Membersihkan newline

            /*
             * Referensi Materi: Deklarasi Array
             * Fungsi & Tujuan: Menyiapkan 'laci' memori sebanyak 'jumlahPenyewa'.
             */
            String[] namaPenyewa = new String[jumlahPenyewa];
            int[] jenisPS = new int[jumlahPenyewa];       // 3 = PS3, 4 = PS4, 5 = PS5
            int[] durasiSewa = new int[jumlahPenyewa];    // Dalam Jam
            int[] tagihan = new int[jumlahPenyewa];
            int totalPendapatan = 0;

            System.out.println("\n--- INPUT DATA PENYEWA ---");
            
            // For Loop: Memproses input untuk setiap penyewa
            for (int i = 0; i < jumlahPenyewa; i++) {
                System.out.println("Penyewa ke-" + (i + 1) + ":");

                System.out.print("  Nama Panggilan  : ");
                namaPenyewa[i] = input.nextLine();

                // Validasi input jenis PS
                boolean jenisValid = false;
                while (!jenisValid) {
                    System.out.print("  Pilih Mesin (3=PS3, 4=PS4, 5=PS5): ");
                    if (input.hasNextInt()) {
                        jenisPS[i] = input.nextInt();
                        if (jenisPS[i] == 3 || jenisPS[i] == 4 || jenisPS[i] == 5) {
                            jenisValid = true;
                        } else {
                            System.out.println("    Error: Hanya tersedia PS3, PS4, atau PS5!");
                        }
                    } else {
                        System.out.println("    Error: Masukkan angka 3, 4, atau 5!");
                        input.next(); // Buang input salah
                    }
                }

                // Validasi input durasi
                boolean durasiValid = false;
                while (!durasiValid) {
                    System.out.print("  Durasi Main (Jam): ");
                    if (input.hasNextInt()) {
                        durasiSewa[i] = input.nextInt();
                        if (durasiSewa[i] > 0) {
                            durasiValid = true;
                        } else {
                            System.out.println("    Error: Durasi minimal 1 jam!");
                        }
                    } else {
                        System.out.println("    Error: Masukkan angka yang valid!");
                        input.next(); // Buang input salah
                    }
                }
                input.nextLine(); // Membersihkan newline

                // Perhitungan tagihan menggunakan Switch-Case (Materi sebelumnya)
                int tarifPerJam = 0;
                switch (jenisPS[i]) {
                    case 3:
                        tarifPerJam = 5000;
                        break;
                    case 4:
                        tarifPerJam = 8000;
                        break;
                    case 5:
                        tarifPerJam = 15000;
                        break;
                }

                tagihan[i] = tarifPerJam * durasiSewa[i];
                
                // Jika sewa lebih dari 3 jam, beri diskon potongan 10%
                if (durasiSewa[i] > 3) {
                    int diskon = tagihan[i] * 10 / 100;
                    tagihan[i] -= diskon; 
                    System.out.println("  *Mendapat diskon 10% karena main > 3 jam!");
                }

                totalPendapatan += tagihan[i];
                System.out.println("  Tagihan         : Rp " + tagihan[i] + "\n");
            }

            // Menampilkan Rekap Tagihan
            System.out.println("=====================================================");
            System.out.println("              REKAP TAGIHAN PENYEWAAN                ");
            System.out.println("=====================================================");
            System.out.println("No | Nama       | Mesin | Durasi (Jam) | Tagihan     ");
            System.out.println("-----------------------------------------------------");
            
            // For Loop untuk menampilkan isi array
            for (int i = 0; i < jumlahPenyewa; i++) {
                System.out.println((i + 1) + "  | " + namaPenyewa[i] + " \t| PS" + jenisPS[i] + "   | " + durasiSewa[i] + "            | Rp " + tagihan[i]);
            }
            System.out.println("-----------------------------------------------------");
            System.out.println("TOTAL PENDAPATAN SESI INI : Rp " + totalPendapatan);
            System.out.println("=====================================================\n");

            // Tanya user apakah ingin memulai sesi rekap baru
            System.out.print("Apakah ingin merekap data sesi/hari berikutnya? (Y/T): ");
            lanjutSesi = input.nextLine();

        } while (lanjutSesi.equalsIgnoreCase("Y"));

        System.out.println("Program Dihentikan. Jangan lupa matikan AC dan rolling door ditutup!");
        input.close();
    }
}
