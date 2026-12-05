import java.util.Scanner;

public class Warkop_1B_Input {
    public static void main(String[] args) {
        // MATERI: TIPE DATA & VARIABEL (VERSI INPUT)
        // RELEVANSI: Mengambil data dinamis dari interaksi kasir warkop dengan program.
        
        // Menginisialisasi Scanner untuk membaca input dari keyboard
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("   SISTEM KASIR WARKOP (VERSI INPUT)     ");
        System.out.println("=========================================\n");

        // PROSES INPUT
        // Alasan: Program harus bersifat dinamis. Data diambil dari user saat program berjalan.
        
        System.out.print("Masukkan Nama Pelanggan : ");
        // nextLine() digunakan untuk membaca inputan teks (termasuk spasi)
        String namaPelanggan = input.nextLine();

        System.out.print("Masukkan Nama Menu      : ");
        String pesananMenu = input.nextLine();

        System.out.print("Harga Satuan (Rp)       : ");
        // nextInt() digunakan untuk membaca inputan bilangan bulat
        int hargaMenu = input.nextInt();

        System.out.print("Jumlah Pesan            : ");
        int jumlahPesan = input.nextInt();

        System.out.print("Apakah Dibungkus? (true/false): ");
        // nextBoolean() digunakan untuk membaca inputan true/false
        boolean isBungkus = input.nextBoolean();

        // OUTPUT DATA YANG TELAH DIINPUT
        // Tujuan: Memverifikasi bahwa data telah tersimpan dengan baik di dalam variabel
        System.out.println("\n--- DATA PESANAN TERSIMPAN ---");
        System.out.println("Pelanggan : " + namaPelanggan);
        System.out.println("Pesanan   : " + pesananMenu + " (" + jumlahPesan + " porsi)");
        System.out.println("Harga     : Rp " + hargaMenu);
        System.out.println("Bungkus?  : " + (isBungkus ? "Ya (Takeaway)" : "Tidak (Dine-in)"));

        // Menutup scanner untuk mencegah memory leak
        input.close();
    }
}
