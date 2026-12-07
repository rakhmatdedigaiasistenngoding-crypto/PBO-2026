public class RentalPS_1A_Statis {
    public static void main(String[] args) {
        // MATERI: TIPE DATA & VARIABEL (VERSI STATIS)
        // RELEVANSI: Sistem pendataan rental PlayStation.
        
        System.out.println("=========================================");
        System.out.println("       RENTAL PS BOCIL KEMATIAN          ");
        System.out.println("=========================================\n");

        // Tipe Data String (Teks)
        String namaPenyewa = "Agus Knalpot";
        String jenisKonsol = "PlayStation 4";

        // Tipe Data Byte (Angka kecil)
        // Alasan: Nomor TV/Bilik rental PS biasanya tidak melebihi 127 bilik, menghemat memori.
        byte nomorTV = 5;

        // Tipe Data Integer (Bilangan Bulat)
        int lamaSewaJam = 3;
        int tarifPerJam = 8000;

        // Tipe Data Boolean
        // Alasan: Status apakah dia nambah waktu (extend) atau tidak
        boolean isNambahWaktu = false;

        // Tipe Data Char
        // Alasan: Menyimpan grade membership pelanggan (A/B/C)
        char gradeMember = 'B';

        System.out.println("--- DATA PENYEWAAN ---");
        System.out.println("Penyewa       : " + namaPenyewa);
        System.out.println("Grade Member  : " + gradeMember);
        System.out.println("Konsol & TV   : " + jenisKonsol + " (TV " + nomorTV + ")");
        System.out.println("Lama Sewa     : " + lamaSewaJam + " Jam");
        System.out.println("Tarif/Jam     : Rp " + tarifPerJam);
        System.out.println("Extend Waktu? : " + isNambahWaktu);
    }
}
