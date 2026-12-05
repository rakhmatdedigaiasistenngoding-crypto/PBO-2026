import java.util.Scanner;

public class UangKas_4_Perulangan {
    public static void main(String[] args) {
        /*
         * ====================================================================================
         * STUDI KASUS 3: SISTEM UANG KAS KELAS (BAB 4: PERULANGAN & ARRAY)
         * ====================================================================================
         * 
         * Referensi Materi: Array (Larik), Perulangan (For, While, Do-While), Modulo.
         * Relevansi: 
         * Dalam sebuah kelas, bendahara akan menagih uang kas ke banyak siswa.
         * Tentu sangat merepotkan jika harus merestart program untuk setiap siswa.
         * Array digunakan untuk menyimpan daftar nama siswa yang membayar hari ini
         * dan berapa nominal yang mereka bayar.
         * 
         * Alasan Penggunaan:
         * 1. Array: Menyimpan kumpulan data nama pembayar, jumlah minggu, dan nominal bayar.
         * 2. For Loop: Efisien untuk melooping input berdasarkan jumlah siswa yang bayar.
         * 3. While Loop: Digunakan untuk memvalidasi bahwa uang yang dibayarkan 
         *    adalah kelipatan dari iuran mingguan (menggunakan operator modulo %).
         * 4. Do-While Loop: Agar bendahara bisa menambah sesi pencatatan lain 
         *    tanpa mematikan aplikasi.
         * ====================================================================================
         */

        Scanner input = new Scanner(System.in);
        String lanjutCatat; // Penentu pengulangan aplikasi (do-while utama)
        final int TARIF_MINGGUAN = 5000; // Menggunakan konstanta untuk tarif tetap

        System.out.println("=============================================");
        System.out.println("    SISTEM PENCATATAN UANG KAS KELAS 12A     ");
        System.out.println("=============================================");

        do {
            int jumlahSiswa = 0;
            boolean isInputValid = false;

            /*
             * Fungsi & Tujuan: Memastikan bendahara menginput angka yang valid
             * untuk jumlah siswa yang membayar kas pada sesi/hari tersebut.
             */
            while (!isInputValid) {
                System.out.print("\nBerapa siswa yang membayar kas hari ini? : ");
                if (input.hasNextInt()) {
                    jumlahSiswa = input.nextInt();
                    if (jumlahSiswa > 0) {
                        isInputValid = true;
                    } else {
                        System.out.println("Error: Jumlah siswa minimal 1!");
                    }
                } else {
                    System.out.println("Error: Anda harus memasukkan angka!");
                    input.next(); // Buang input salah
                }
            }
            input.nextLine(); // Membersihkan newline

            // Deklarasi Array sesuai dengan jumlah siswa yang membayar
            String[] namaSiswa = new String[jumlahSiswa];
            int[] bayarSiswa = new int[jumlahSiswa];
            int[] jumlahMinggu = new int[jumlahSiswa];
            int totalKasTerkumpul = 0;

            System.out.println("\n--- INPUT DATA PEMBAYARAN ---");
            System.out.println("Catatan: Tarif Kas adalah Rp " + TARIF_MINGGUAN + " / minggu.");
            
            // For Loop untuk input data tiap siswa
            for (int i = 0; i < jumlahSiswa; i++) {
                System.out.println("Siswa ke-" + (i + 1) + ":");

                System.out.print("  Nama Siswa    : ");
                namaSiswa[i] = input.nextLine();

                // Validasi input nominal uang menggunakan while & modulo
                boolean nominalValid = false;
                while (!nominalValid) {
                    System.out.print("  Nominal Bayar : Rp ");
                    if (input.hasNextInt()) {
                        bayarSiswa[i] = input.nextInt();
                        
                        /*
                         * Penggunaan Modulo (%)
                         * Jika sisa bagi pembayaran dengan tarif mingguan adalah 0,
                         * maka uang tersebut pas kelipatan mingguan (tidak ada receh sisa).
                         */
                        if (bayarSiswa[i] > 0 && bayarSiswa[i] % TARIF_MINGGUAN == 0) {
                            nominalValid = true;
                        } else if (bayarSiswa[i] <= 0) {
                            System.out.println("    Error: Nominal harus lebih besar dari 0!");
                        } else {
                            System.out.println("    Error: Nominal harus kelipatan Rp " + TARIF_MINGGUAN + "!");
                        }
                    } else {
                        System.out.println("    Error: Masukkan angka nominal yang valid!");
                        input.next(); // Buang input salah
                    }
                }
                input.nextLine(); // Membersihkan newline
                
                // Menghitung uang tersebut menutupi tunggakan berapa minggu
                jumlahMinggu[i] = bayarSiswa[i] / TARIF_MINGGUAN;
                totalKasTerkumpul += bayarSiswa[i];
                
                System.out.println("  *Terhitung bayar untuk " + jumlahMinggu[i] + " minggu.\n");
            }

            // Menampilkan Laporan Harian
            System.out.println("=================================================");
            System.out.println("         LAPORAN PENERIMAAN KAS HARI INI         ");
            System.out.println("=================================================");
            System.out.println("No | Nama Siswa       | Jml Minggu | Nominal     ");
            System.out.println("-------------------------------------------------");
            
            // For Loop untuk menampilkan rekapan array
            for (int i = 0; i < jumlahSiswa; i++) {
                System.out.println((i + 1) + "  | " + namaSiswa[i] + " \t      | " + jumlahMinggu[i] + " minggu   | Rp " + bayarSiswa[i]);
            }
            System.out.println("-------------------------------------------------");
            System.out.println("TOTAL UANG KAS MASUK HARI INI : Rp " + totalKasTerkumpul);
            System.out.println("=================================================\n");

            // Konfirmasi untuk melanjutkan program
            System.out.print("Apakah ada rombongan siswa lain yang mau bayar? (Y/T): ");
            lanjutCatat = input.nextLine();

        } while (lanjutCatat.equalsIgnoreCase("Y"));

        System.out.println("Pencatatan selesai. Pastikan uang kas disimpan dengan aman!");
        input.close();
    }
}
