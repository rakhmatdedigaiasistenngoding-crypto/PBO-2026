import java.util.Scanner;

public class Warkop_2_Operator {
    public static void main(String[] args) {
        // MATERI: OPERATOR (Aritmatika, Penugasan, Relasional)
        // RELEVANSI: Mengolah data pesanan mentah (harga dan jumlah) menjadi total harga, pajak, dan kembalian.
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("     SISTEM KASIR WARKOP (OPERATOR)      ");
        System.out.println("=========================================\n");

        // 1. INPUT DATA (Melanjutkan dari materi sebelumnya)
        System.out.print("Pelanggan       : ");
        String namaPelanggan = input.nextLine();

        System.out.print("Harga Satuan Rp : ");
        int hargaMenu = input.nextInt();

        System.out.print("Jumlah Pesan    : ");
        int jumlahPesan = input.nextInt();

        System.out.print("Uang Dibayar Rp : ");
        int uangBayar = input.nextInt();

        // 2. OPERATOR ARITMATIKA (Perkalian '*')
        // Fungsi: Menghitung total kotor (subtotal).
        // Alasan: Harga satuan harus dikalikan dengan jumlah pesanan.
        int subtotal = hargaMenu * jumlahPesan;

        // 3. OPERATOR ARITMATIKA & CASTING (Pembagian '/' atau Perkalian '*')
        // Fungsi: Menghitung pajak restoran (PPN) 11%.
        // Alasan: PPN dihitung dari 11% subtotal. Casting (int) diperlukan karena (subtotal * 0.11) menghasilkan angka desimal (double), sedangkan variabel pajak bertipe int.
        int pajak = (int) (subtotal * 0.11);

        // 4. OPERATOR ARITMATIKA (Penjumlahan '+')
        // Fungsi: Mendapatkan total akhir yang harus dibayar pelanggan.
        int totalBersih = subtotal + pajak;

        // 5. OPERATOR ARITMATIKA (Pengurangan '-')
        // Fungsi: Menghitung jumlah uang kembalian.
        int kembalian = uangBayar - totalBersih;

        // 6. OPERATOR RELASIONAL (Lebih Besar Sama Dengan '>=')
        // Fungsi: Mengecek apakah pelanggan membayar dengan uang pas atau lebih (uangnya cukup).
        // Hasilnya berupa nilai boolean (true/false).
        boolean isUangCukup = uangBayar >= totalBersih;

        // 7. OPERATOR PENUGASAN GABUNGAN (Compound Assignment '+=')
        // Fungsi: Simulasi menambahkan pendapatan hari ini ke dalam kas warkop.
        int kasWarkopHariIni = 500000; // Saldo kas awal
        kasWarkopHariIni += totalBersih; // Sama dengan: kasWarkopHariIni = kasWarkopHariIni + totalBersih;

        // OUTPUT HASIL PERHITUNGAN
        System.out.println("\n--- STRUK PEMBAYARAN WARKOP ---");
        System.out.println("Atas Nama    : " + namaPelanggan);
        System.out.println("Subtotal     : Rp " + subtotal);
        System.out.println("Pajak (11%)  : Rp " + pajak);
        System.out.println("Total Bayar  : Rp " + totalBersih);
        System.out.println("Uang Diberi  : Rp " + uangBayar);
        System.out.println("Uang Cukup?  : " + isUangCukup);
        System.out.println("Kembalian    : Rp " + kembalian);
        System.out.println("-------------------------------");
        System.out.println("Update Saldo Kas Warkop: Rp " + kasWarkopHariIni);

        input.close();
    }
}
