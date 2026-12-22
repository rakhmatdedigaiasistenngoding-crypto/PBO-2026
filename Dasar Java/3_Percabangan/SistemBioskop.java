import java.util.Scanner;

public class SistemBioskop {
    public static void main(String[] args) {
        
        // Scanner digunakan untuk mengambil input dari user melalui terminal/konsol
        Scanner input = new Scanner(System.in);
        
        System.out.println("=========================================");
        System.out.println("          SISTEM TIKET BIOSKOP           ");
        System.out.println("=========================================\n");

        System.out.print("Masukkan umur penonton: ");
        int umur = input.nextInt();
        
        // MENGGUNAKAN IF - ELSE IF - ELSE
        // Percabangan ini digunakan untuk mengecek kondisi yang sifatnya range (rentang nilai)
        // atau kondisi yang lebih kompleks.
        
        System.out.println("\n--- Pengecekan Kategori Umur ---");
        
        if (umur < 0) {
            System.out.println("Peringatan: Umur tidak valid!");
        } else if (umur <= 12) {
            System.out.println("Kategori: Anak-anak");
            System.out.println("Harga Tiket: Rp 25.000");
            System.out.println("Rekomendasi Film: Animasi & Kartun (Rating SU)");
        } else if (umur >= 13 && umur <= 17) {
            System.out.println("Kategori: Remaja");
            System.out.println("Harga Tiket: Rp 35.000");
            System.out.println("Rekomendasi Film: Action & Komedi Remaja (Rating R13+)");
        } else if (umur >= 18 && umur <= 55) {
            System.out.println("Kategori: Dewasa");
            System.out.println("Harga Tiket: Rp 50.000");
            System.out.println("Rekomendasi Film: Semua Genre (Rating D18+)");
        } else {
            System.out.println("Kategori: Lansia");
            System.out.println("Harga Tiket: Rp 30.000 (Diskon Lansia)");
            System.out.println("Rekomendasi Film: Drama & Dokumenter");
        }

        System.out.println("\n--- Pilihan Studio Bioskop ---");
        System.out.println("1. Reguler (2D)");
        System.out.println("2. Premium (3D)");
        System.out.println("3. VIP (Kursi Sofa + Makan)");
        System.out.print("Pilih tipe studio (1/2/3): ");
        int pilihanStudio = input.nextInt();

        // MENGGUNAKAN SWITCH - CASE
        // Percabangan ini sangat cocok untuk mengecek nilai pasti (exact value)
        // seperti menu pilihan angka atau karakter huruf tertentu.
        
        System.out.println("\n--- Konfirmasi Studio ---");
        
        switch (pilihanStudio) {
            case 1:
                System.out.println("Anda memilih Studio Reguler.");
                System.out.println("Fasilitas: Kursi standar, layar 2D.");
                break; // 'break' wajib agar program tidak mengeksekusi case di bawahnya
            case 2:
                System.out.println("Anda memilih Studio Premium.");
                System.out.println("Fasilitas: Kursi ergonomis, kacamata 3D.");
                break;
            case 3:
                System.out.println("Anda memilih Studio VIP.");
                System.out.println("Fasilitas: Sofa bed, selimut, welcome drink & popcorn.");
                break;
            default:
                // 'default' dieksekusi jika input tidak cocok dengan case manapun (mirip 'else')
                System.out.println("Pilihan tidak tersedia! Memilihkan Studio Reguler secara otomatis.");
                break;
        }

        // PERCABANGAN TERNARY OPERATOR
        // Ini adalah bentuk singkat dari if-else untuk satu baris kode
        // Format: (kondisi) ? nilai_jika_benar : nilai_jika_salah;
        
        System.out.print("\nApakah Anda punya kartu member? (true/false): ");
        boolean isMember = input.nextBoolean();
        
        String statusDiskon = (isMember == true) ? "Mendapat Diskon Member 10%" : "Tidak Dapat Diskon";
        
        System.out.println("Status Promo: " + statusDiskon);
        
        System.out.println("\n=========================================");
        System.out.println("      SELAMAT MENONTON FILM ANDA!        ");
        System.out.println("=========================================");

        // Menutup scanner (good practice untuk mencegah memori bocor)
        input.close();
    }
}
