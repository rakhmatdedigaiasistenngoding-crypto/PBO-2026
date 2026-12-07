import java.util.Scanner;

public class GameTebakAngka {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        
        System.out.println("=========================================");
        System.out.println("          GAME TEBAK ANGKA AJAIB         ");
        System.out.println("=========================================\n");

        // 1. PERULANGAN FOR (For Loop)
        // Digunakan ketika kita sudah tahu persis berapa kali perulangan akan dilakukan.
        // Di sini kita membuat efek loading sebelum game dimulai.
        System.out.print("Memuat Game: ");
        for (int i = 1; i <= 5; i++) {
            System.out.print(i + "... ");
            try {
                // Menunda eksekusi selama 500ms agar terlihat seperti loading beneran
                Thread.sleep(500); 
            } catch (InterruptedException e) {
                System.out.println("Terjadi kesalahan.");
            }
        }
        System.out.println("Selesai!\n");

        // Konfigurasi Game
        int angkaRahasia = 73; // Angka yang harus ditebak
        int nyawa = 3;         // Kesempatan menebak
        int tebakanPemain;
        boolean menang = false;

        System.out.println("Aturan Main:");
        System.out.println("- Saya memikirkan sebuah angka dari 1 - 100.");
        System.out.println("- Anda memiliki " + nyawa + " kesempatan (nyawa) untuk menebaknya.");

        // 2. PERULANGAN WHILE (While Loop)
        // Digunakan ketika kita tidak tahu pasti berapa kali mengulang, 
        // tapi kita tahu KONDISI kapan perulangan harus berhenti.
        // Di sini: Ulangi TERUS SELAMA nyawa lebih dari 0 DAN belum menang.
        
        while (nyawa > 0 && menang == false) {
            System.out.print("\nMasukkan tebakan Anda: ");
            tebakanPemain = input.nextInt();

            if (tebakanPemain == angkaRahasia) {
                System.out.println("🎉 TEPAT SEKALI! Angkanya adalah " + angkaRahasia);
                menang = true; // Mengubah status menang menjadi true agar keluar dari loop
            } else {
                nyawa--; // Mengurangi 1 nyawa (Sama dengan: nyawa = nyawa - 1)
                
                // Memberikan petunjuk
                if (tebakanPemain < angkaRahasia) {
                    System.out.println("❌ Terlalu KECIL!");
                } else {
                    System.out.println("❌ Terlalu BESAR!");
                }
                
                System.out.println("Sisa nyawa: " + nyawa);
            }
        }

        // Pengecekan setelah loop selesai (apakah dia menang atau nyawanya habis)
        if (menang) {
            System.out.println("\nSelamat! Anda memenangkan permainan ini.");
        } else {
            System.out.println("\nGAME OVER! Anda kehabisan nyawa.");
            System.out.println("Angka rahasianya adalah: " + angkaRahasia);
        }

        // 3. PERULANGAN DO-WHILE (Do-While Loop)
        // Mirip dengan while, bedanya: DO-WHILE pasti dieksekusi MINIMAL 1 KALI,
        // karena pengecekan kondisi dilakukan di akhir (bawah).
        
        System.out.println("\n--- Fitur Tambahan ---");
        int pilihanMenu;
        do {
            System.out.println("Ketik '1' untuk melihat Credit Title, atau '0' untuk Keluar.");
            System.out.print("Pilihan Anda: ");
            pilihanMenu = input.nextInt();
            
            if (pilihanMenu == 1) {
                System.out.println("\nCREDIT TITLE:");
                System.out.println("Dibuat oleh : Warkop Coder");
                System.out.println("Tahun       : 2026\n");
            } else if (pilihanMenu != 0) {
                System.out.println("Input tidak valid. Coba lagi!\n");
            }
            
        // Ulangi terus selama pilihanMenu BUKAN 0
        } while (pilihanMenu != 0); 
        
        System.out.println("Program selesai. Sampai jumpa!");
        
        input.close();
    }
}
