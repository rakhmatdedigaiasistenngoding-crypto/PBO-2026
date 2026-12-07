import java.util.Scanner;

public class UangKas_2_Operator {
    public static void main(String[] args) {
        // MATERI: OPERATOR (Aritmatika, Penugasan, Sisa Bagi / Modulo)
        // RELEVANSI: Menghitung status lunas, tunggakan, dan akumulasi uang kas kelas.
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("      SISTEM UANG KAS KELAS (OPERATOR)   ");
        System.out.println("=========================================\n");

        // Saldo kas kelas saat ini sebelum ada yang bayar
        int totalUangKasDiLaci = 150000; 

        System.out.print("Nama Siswa Penyetor  : ");
        String namaSiswa = input.nextLine();

        System.out.print("Nominal Kewajiban Rp : ");
        int nominalWajib = input.nextInt();

        System.out.print("Nominal Disetor   Rp : ");
        int nominalDibayar = input.nextInt();

        // 1. OPERATOR PENGURANGAN (-)
        // Fungsi: Menghitung sisa tunggakan yang harus dibayar.
        // Jika hasil negatif, berarti dia membayar lebih dari kewajiban (kembalian/masuk tabungan).
        int sisaTunggakan = nominalWajib - nominalDibayar;

        // 2. OPERATOR RELASIONAL (==)
        // Fungsi: Mengecek apakah sisa tunggakan = 0, yang artinya LUNAS.
        boolean isLunas = (sisaTunggakan == 0);

        // 3. OPERATOR COMPOUND ASSIGNMENT (+=)
        // Fungsi: Menambahkan uang yang baru disetor ke total uang kas yang ada di laci bendahara.
        totalUangKasDiLaci += nominalDibayar;

        // 4. OPERATOR MODULO / SISA BAGI (%)
        // Fungsi: Mengetahui apakah uang yang disetor merupakan kelipatan dari Rp 5.000.
        // Alasan: Bendahara kelas seringkali menolak uang receh (ratusan perak), jadi dibatasi kelipatan ribu.
        boolean isNominalValid = (nominalDibayar % 5000 == 0);

        System.out.println("\n--- STATUS PEMBAYARAN KAS ---");
        System.out.println("Siswa          : " + namaSiswa);
        System.out.println("Disetor        : Rp " + nominalDibayar);
        System.out.println("Kewajiban      : Rp " + nominalWajib);
        System.out.println("Nominal Valid? : " + isNominalValid + " (Kelipatan 5rb)");
        System.out.println("Sisa Tunggakan : Rp " + sisaTunggakan);
        System.out.println("Status Lunas   : " + isLunas);
        System.out.println("-----------------------------");
        System.out.println("Total Uang Kas Kelas Saat Ini: Rp " + totalUangKasDiLaci);

        input.close();
    }
}
