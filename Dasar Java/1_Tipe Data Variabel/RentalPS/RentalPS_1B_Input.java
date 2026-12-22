import java.util.Scanner;

public class RentalPS_1B_Input {
    public static void main(String[] args) {
        // MATERI: TIPE DATA & VARIABEL (VERSI INPUT)
        // RELEVANSI: Menginput data pelanggan yang akan main PS.
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("   INPUT DATA PENYEWAAN RENTAL PS        ");
        System.out.println("=========================================\n");

        System.out.print("Masukkan Nama Penyewa  : ");
        String namaPenyewa = input.nextLine();

        System.out.print("Masukkan Jenis Konsol  : ");
        String jenisKonsol = input.nextLine();

        System.out.print("Nomor TV (1-20)        : ");
        byte nomorTV = input.nextByte(); // Menggunakan nextByte() karena tipe datanya byte

        System.out.print("Lama Sewa (Jam)        : ");
        int lamaSewaJam = input.nextInt();

        System.out.print("Tarif per Jam (Rp)     : ");
        int tarifPerJam = input.nextInt();

        System.out.println("\n--- DATA PENYEWAAN BERHASIL DISIMPAN ---");
        System.out.println("Atas Nama  : " + namaPenyewa + " (TV " + nomorTV + ")");
        System.out.println("Main       : " + jenisKonsol + " selama " + lamaSewaJam + " jam.");
        System.out.println("Biaya/Jam  : Rp " + tarifPerJam);

        input.close();
    }
}
