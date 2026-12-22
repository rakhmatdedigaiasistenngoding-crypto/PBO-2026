public class UangKas_1A_Statis {
    public static void main(String[] args) {
        // MATERI: TIPE DATA & VARIABEL (VERSI STATIS)
        // RELEVANSI: Pencatatan manual data pembayaran uang kas siswa oleh bendahara kelas.
        
        System.out.println("=========================================");
        System.out.println("     SISTEM CATATAN UANG KAS KELAS       ");
        System.out.println("=========================================\n");

        // String: Nama siswa dan bulan pembayaran
        String namaSiswa = "Siti Aminah";
        String bulanBayar = "Agustus";

        // Integer: Menyimpan nominal uang
        int nominalWajib = 10000;
        int nominalDibayar = 15000; // Kadang ada yang bayar lebih untuk tabungan

        // Double: Jika ada persentase denda keterlambatan (misal 5% denda)
        double persentaseDenda = 0.05;

        // Boolean: Menandai apakah siswa tersebut sudah lunas atau belum
        boolean isLunas = true;

        System.out.println("--- BUKTI PEMBAYARAN KAS ---");
        System.out.println("Nama Siswa   : " + namaSiswa);
        System.out.println("Untuk Bulan  : " + bulanBayar);
        System.out.println("Tagihan      : Rp " + nominalWajib);
        System.out.println("Uang Masuk   : Rp " + nominalDibayar);
        System.out.println("Status Lunas : " + isLunas);
    }
}
