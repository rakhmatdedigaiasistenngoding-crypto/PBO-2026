import java.util.Scanner;

public class UangKas_1B_Input {
    public static void main(String[] args) {
        // MATERI: TIPE DATA & VARIABEL (VERSI INPUT)
        // RELEVANSI: Sistem dinamis bagi bendahara untuk mencatat setoran siswa.
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("       INPUT SETORAN KAS KELAS           ");
        System.out.println("=========================================\n");

        System.out.print("Nama Siswa Penyetor   : ");
        String namaSiswa = input.nextLine();

        System.out.print("Bayar untuk Bulan     : ");
        String bulanBayar = input.nextLine();

        System.out.print("Target Kas (Rp)       : ");
        int nominalWajib = input.nextInt();

        System.out.print("Nominal Disetor (Rp)  : ");
        int nominalDibayar = input.nextInt();

        System.out.println("\n--- DATA SETORAN DITERIMA ---");
        System.out.println("Siswa      : " + namaSiswa);
        System.out.println("Bulan      : " + bulanBayar);
        System.out.println("Target     : Rp " + nominalWajib);
        System.out.println("Disetor    : Rp " + nominalDibayar);
        System.out.println("-----------------------------");

        input.close();
    }
}
