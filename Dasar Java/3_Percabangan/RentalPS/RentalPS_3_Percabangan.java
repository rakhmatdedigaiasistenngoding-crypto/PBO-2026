import java.util.Scanner;

public class RentalPS_3_Percabangan {
    public static void main(String[] args) {
        // MATERI: PERCABANGAN (If-Else, String Equals, Ternary Operator)
        // RELEVANSI: Menentukan tarif PS yang berbeda (PS3, PS4, PS5) dan menerapkan aturan denda jika bermain lewat batas jam operasional.
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("    BILLING RENTAL PS (PERCABANGAN)      ");
        System.out.println("=========================================\n");

        System.out.println("Pilihan Konsol: PS3 / PS4 / PS5");
        System.out.print("Masukkan jenis konsol: ");
        String jenisKonsol = input.nextLine();

        int tarifPerJam = 0;

        // 1. PERCABANGAN DENGAN STRING (IF-ELSE IF)
        // Alasan: Membandingkan teks di Java tidak bisa pakai '==', harus pakai fungsi .equalsIgnoreCase()
        // Fungsi ini mengecek apakah inputan user sama dengan teks yang disyaratkan (tanpa peduli huruf besar/kecil).
        if (jenisKonsol.equalsIgnoreCase("PS3")) {
            tarifPerJam = 5000;
        } else if (jenisKonsol.equalsIgnoreCase("PS4")) {
            tarifPerJam = 8000;
        } else if (jenisKonsol.equalsIgnoreCase("PS5")) {
            tarifPerJam = 15000;
        } else {
            // Jika inputan aneh / typo
            System.out.println("ERROR: Jenis konsol tidak dikenali!");
            return; // Hentikan program
        }

        System.out.print("Main berapa jam? : ");
        if (!input.hasNextInt()) {
            System.out.println("ERROR: Input jam harus angka!");
            return;
        }
        int lamaSewa = input.nextInt();

        System.out.print("Main di ruangan VIP? (true/false) : ");
        boolean isVIP = input.nextBoolean();

        int biayaMain = tarifPerJam * lamaSewa;
        
        // 2. PERCABANGAN TERNARY OPERATOR
        // Fungsi: Cara super singkat dari If-Else jika hanya untuk menset sebuah nilai (satu baris).
        // Format: (kondisi) ? nilai_benar : nilai_salah
        // Alasan: Ruang VIP dikenakan biaya tambahan Rp 10.000 (flat). Jika tidak, tambahan 0.
        int biayaVIP = isVIP ? 10000 : 0;
        
        int totalBiaya = biayaMain + biayaVIP;

        // 3. PERCABANGAN LOGIKA MAJEMUK (AND '&&')
        // Alasan: Memberikan bonus jam main HANYA jika main lama DAN bukan di ruang VIP (karena VIP sudah mewah).
        if (lamaSewa >= 5 && !isVIP) {
            System.out.println("PROMO: Anda main 5 jam atau lebih di luar VIP, dapat tambahan waktu GRATIS 1 Jam!");
            lamaSewa += 1;
        }

        System.out.println("\n--- TOTAL BILLING ---");
        System.out.println("Konsol        : " + jenisKonsol.toUpperCase());
        System.out.println("Tarif/Jam     : Rp " + tarifPerJam);
        System.out.println("Lama Main     : " + lamaSewa + " Jam (Termasuk bonus jika ada)");
        System.out.println("Biaya Ruangan : Rp " + biayaVIP + (isVIP ? " (VIP)" : " (Reguler)"));
        System.out.println("---------------------");
        System.out.println("TOTAL         : Rp " + totalBiaya);

        input.close();
    }
}
