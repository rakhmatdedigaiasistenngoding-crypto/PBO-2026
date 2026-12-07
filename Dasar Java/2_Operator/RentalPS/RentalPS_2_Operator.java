import java.util.Scanner;

public class RentalPS_2_Operator {
    public static void main(String[] args) {
        // MATERI: OPERATOR (Aritmatika, Logika, Relasional)
        // RELEVANSI: Menghitung biaya rental PS yang dipengaruhi oleh lama main dan tambahan aksesori (stik).
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("     BILLING RENTAL PS (OPERATOR)        ");
        System.out.println("=========================================\n");

        System.out.print("Nama Penyewa          : ");
        String namaPenyewa = input.nextLine();

        System.out.print("Tarif per Jam (Rp)    : ");
        int tarifPerJam = input.nextInt();

        System.out.print("Lama Main (Jam)       : ");
        int lamaSewaJam = input.nextInt();

        System.out.print("Sewa Stik Tambahan? (1=Ya / 0=Tidak): ");
        int pilihanStik = input.nextInt();

        // 1. OPERATOR ARITMATIKA (Perkalian)
        // Fungsi: Hitung biaya dasar main.
        int biayaDasar = tarifPerJam * lamaSewaJam;

        // 2. OPERATOR PENUGASAN (=)
        // Fungsi: Tentukan tarif stik tambahan.
        int tarifStikTambahan = 5000; 
        
        // Menggunakan perkalian untuk menentukan apakah dikenakan biaya stik
        // Jika pilihanStik = 1 (Ya), maka 1 * 5000 = 5000. Jika 0 (Tidak), maka 0 * 5000 = 0.
        int totalBiayaStik = pilihanStik * tarifStikTambahan;

        // 3. OPERATOR ARITMATIKA (Penjumlahan)
        // Fungsi: Total biaya keseluruhan (Biaya dasar + stik).
        int totalBayar = biayaDasar + totalBiayaStik;

        // 4. OPERATOR INCREMENT (++)
        // Fungsi: Menambah jumlah jam jika pelanggan meminta nambah 1 jam secara instan (bonus/promo otomatis).
        // Alasan: Memudahkan penambahan nilai +1 tanpa menulis variabel = variabel + 1.
        lamaSewaJam++; // Misal sedang ada promo "Main dapat free nambah 1 jam".
        
        // 5. OPERATOR RELASIONAL & LOGIKA (>, &&)
        // Fungsi: Mengecek apakah pelanggan ini berhak jadi VIP.
        // Syarat VIP: Total bayar di atas 50.000 DAN main lebih dari 3 jam.
        boolean isEligibleVIP = (totalBayar > 50000) && (lamaSewaJam > 3);

        System.out.println("\n--- RINCIAN BILLING ---");
        System.out.println("Penyewa            : " + namaPenyewa);
        System.out.println("Total Jam Main     : " + lamaSewaJam + " Jam (Termasuk bonus 1 jam)");
        System.out.println("Biaya Main         : Rp " + biayaDasar);
        System.out.println("Biaya Tambah Stik  : Rp " + totalBiayaStik);
        System.out.println("TOTAL PEMBAYARAN   : Rp " + totalBayar);
        System.out.println("Berhak Status VIP? : " + isEligibleVIP);

        input.close();
    }
}
