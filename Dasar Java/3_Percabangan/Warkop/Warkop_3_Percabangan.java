import java.util.Scanner;

public class Warkop_3_Percabangan {
    public static void main(String[] args) {
        // MATERI: PERCABANGAN (If-Else, Switch-Case, Nested If, Validasi Input)
        // RELEVANSI: Mengontrol alur program berdasarkan pilihan menu pelanggan, diskon membership, dan memvalidasi jika inputan bukan angka.
        
        Scanner input = new Scanner(System.in);
        
        System.out.println("=========================================");
        System.out.println("      KASIR WARKOP (PERCABANGAN)         ");
        System.out.println("=========================================\n");

        System.out.println("--- MENU WARKOP ---");
        System.out.println("1. Kopi Susu       (Rp 10.000)");
        System.out.println("2. Indomie Telor   (Rp 12.000)");
        System.out.println("3. Roti Bakar      (Rp 15.000)");
        
        System.out.print("Pilih Menu (1-3): ");
        
        // 1. VALIDASI INPUT MENGGUNAKAN IF
        // Fungsi: Mencegah program error (Exception) jika user memasukkan huruf alih-alih angka.
        // hasNextInt() akan bernilai true jika inputan selanjutnya adalah angka bulat.
        if (!input.hasNextInt()) {
            System.out.println("ERROR: Input harus berupa angka!");
            return; // Menghentikan program segera jika input salah
        }
        
        int pilihanMenu = input.nextInt();
        int hargaMenu = 0;
        String namaMenu = "";

        // 2. PERCABANGAN SWITCH-CASE
        // Fungsi: Mengeksekusi blok kode tertentu berdasarkan nilai dari 'pilihanMenu'.
        // Alasan: Switch sangat rapi dan cepat untuk mencocokkan nilai exact (angka menu 1, 2, atau 3).
        switch (pilihanMenu) {
            case 1:
                namaMenu = "Kopi Susu";
                hargaMenu = 10000;
                break; // Wajib agar tidak 'bablas' mengeksekusi case 2
            case 2:
                namaMenu = "Indomie Telor";
                hargaMenu = 12000;
                break;
            case 3:
                namaMenu = "Roti Bakar";
                hargaMenu = 15000;
                break;
            default:
                // Dijalankan jika pilihan bukan 1, 2, atau 3
                System.out.println("Menu tidak tersedia!");
                return; // Keluar dari program
        }

        System.out.print("Jumlah Pesan: ");
        if (!input.hasNextInt()) {
            System.out.println("ERROR: Jumlah harus angka!");
            return;
        }
        int jumlahPesan = input.nextInt();

        // Mencegah pesanan dengan jumlah 0 atau negatif
        if (jumlahPesan <= 0) {
            System.out.println("ERROR: Jumlah pesan minimal 1.");
            return;
        }

        int subtotal = hargaMenu * jumlahPesan;
        
        System.out.print("Apakah Anda Member? (true/false): ");
        boolean isMember = input.nextBoolean();

        int diskon = 0;

        // 3. PERCABANGAN BERSARANG (NESTED IF) & MAJEMUK
        // Fungsi: Mengecek syarat pemberian diskon.
        // Alasan: Diskon memiliki syarat berlapis. Pertama harus member, kedua dilihat dari subtotal belanjanya.
        if (isMember) {
            // Jika dia member, cek lagi subtotal belanjanya (Nested If)
            if (subtotal >= 50000) {
                diskon = 10000; // Diskon besar
                System.out.println("Selamat! Anda mendapat diskon member Spesial Rp 10.000");
            } else if (subtotal >= 20000) {
                diskon = 2000;  // Diskon kecil
                System.out.println("Selamat! Anda mendapat diskon member Rp 2.000");
            } else {
                System.out.println("Tingkatkan belanja Anda untuk mendapat diskon!");
            }
        } else {
            // Jika bukan member, cek apakah subtotal sangat besar, beri bonus gratis gorengan
            if (subtotal >= 100000) {
                System.out.println("BONUS: Gratis 1 Piring Gorengan karena pesanan partai besar!");
            }
        }

        int totalBayar = subtotal - diskon;

        System.out.println("\n--- TOTAL TAGIHAN ---");
        System.out.println("Pesanan  : " + namaMenu + " x" + jumlahPesan);
        System.out.println("Subtotal : Rp " + subtotal);
        System.out.println("Diskon   : Rp " + diskon);
        System.out.println("TOTAL    : Rp " + totalBayar);
        
        System.out.print("\nMasukkan uang pembayaran Rp : ");
        int uangBayar = input.nextInt();

        // 4. PERCABANGAN IF-ELSE (Kondisi 2 Arah)
        // Fungsi: Membandingkan uang yang dibayar dengan total tagihan.
        if (uangBayar == totalBayar) {
            System.out.println("Uang pas. Terima kasih!");
        } else if (uangBayar > totalBayar) {
            System.out.println("Kembalian Anda: Rp " + (uangBayar - totalBayar));
            System.out.println("Terima kasih!");
        } else {
            // Uang kurang
            System.out.println("Maaf, uang Anda kurang Rp " + (totalBayar - uangBayar));
            System.out.println("Transaksi Dibatalkan.");
        }

        input.close();
    }
}
