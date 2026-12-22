public class Warkop_1A_Statis {
    public static void main(String[] args) {
        // MATERI: TIPE DATA & VARIABEL (VERSI STATIS)
        // RELEVANSI: Menyimpan data dasar transaksi di warkop sebelum diproses.
        
        System.out.println("=========================================");
        System.out.println("   SISTEM KASIR WARKOP (VERSI STATIS)    ");
        System.out.println("=========================================\n");

        // 1. Tipe Data String
        // Fungsi: Menyimpan teks.
        // Alasan: Nama pelanggan dan nama menu berupa teks/karakter yang dirangkai.
        String namaPelanggan = "Budi Santoso";
        String pesananMenu = "Kopi Susu Gula Aren";

        // 2. Tipe Data Integer (int)
        // Fungsi: Menyimpan bilangan bulat.
        // Alasan: Harga dan jumlah pesanan tidak memerlukan angka desimal, sehingga int adalah tipe data yang paling efisien dan tepat.
        int hargaMenu = 15000;
        int jumlahPesan = 2;

        // 3. Tipe Data Boolean
        // Fungsi: Menyimpan nilai kebenaran (true/false).
        // Alasan: Status dine-in (makan di tempat) atau bungkus (takeaway) hanya memiliki 2 kemungkinan, sangat pas pakai boolean.
        boolean isBungkus = false;

        // OUTPUT DATA
        // Fungsi: Menampilkan isi variabel yang sudah dideklarasikan ke layar terminal.
        System.out.println("--- DATA PESANAN ---");
        System.out.println("Nama Pelanggan : " + namaPelanggan);
        System.out.println("Menu Dipesan   : " + pesananMenu);
        System.out.println("Harga Satuan   : Rp " + hargaMenu);
        System.out.println("Jumlah Pesan   : " + jumlahPesan + " gelas");
        System.out.println("Dibungkus?     : " + isBungkus);

        System.out.println("\nCatatan: Ini adalah versi data statis (hardcoded). Nilai dimasukkan langsung ke dalam kode.");
    }
}
