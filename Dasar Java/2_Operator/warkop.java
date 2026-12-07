public class warkop {

    public static void main(String[] args) {

        System.out.println("=========================================");
        System.out.println("   SELAMAT DATANG DI WARKOP NUSANTARA    ");
        System.out.println("=========================================\n");

        // VARIASI 1: Deklarasi Identifier murni tanpa inisialisasi awal (Tipe Data
        // String)
        // Identifier adalah nama variabel (namaPelanggan). String digunakan untuk teks.
        String namaPelanggan;
        namaPelanggan = "Budi Santoso";

        // VARIASI 2: Tipe data primitif 'byte' untuk angka kecil (hemat memori)
        // Digunakan untuk nomor meja karena jumlah meja warkop biasanya tidak lebih
        // dari 127
        byte nomorMeja = 12;

        // VARIASI 3: Tipe data primitif 'char' (Karakter)
        // Menyimpan satu huruf. Di sini untuk ukuran porsi kopi: S (Kecil), M (Sedang),
        // L (Besar)
        char ukuranKopi = 'L';

        // VARIASI 4: Tipe data primitif 'boolean' (True/False)
        // Menentukan apakah pelanggan makan di tempat (false) atau dibungkus (true)
        boolean isBungkus = false;

        // VARIASI 5: Variabel Konstanta (Final)
        // Kata kunci 'final' membuat nilai variabel tidak bisa diubah lagi (tetap).
        // Tipe 'double' digunakan karena persentase pajak memiliki nilai desimal (11%).
        final double PAJAK_PPN = 0.11;

        // VARIASI 6: Tipe data primitif 'int' (Integer) dengan inisialisasi
        // Digunakan untuk harga barang dan jumlah barang (bilangan bulat)
        int hargaKopiSusu = 8000;
        int hargaIndomieTelor = 12000;
        int jumlahKopi = 2;
        int jumlahIndomie = 3;

        System.out.println("--- DATA PESANAN ---");
        System.out.println("Pelanggan : " + namaPelanggan + " (Meja " + nomorMeja + ")");
        System.out.println("Bungkus?  : " + isBungkus);
        System.out.println("Ukuran    : " + ukuranKopi);

        // VARIASI 7: Operator Aritmatika - Perkalian (*)
        // Menghitung subtotal per item dengan mengalikan harga dan jumlah
        int subtotalKopi = hargaKopiSusu * jumlahKopi;
        int subtotalIndomie = hargaIndomieTelor * jumlahIndomie;

        // VARIASI 8: Operator Aritmatika - Penjumlahan (+)
        // Menambahkan subtotal Kopi dan Indomie untuk mendapatkan total kotor
        int totalKotor = subtotalKopi + subtotalIndomie;

        System.out.println("\n--- RINCIAN BIAYA ---");
        System.out.println("Subtotal Kopi   \t " + hargaKopiSusu + " x " + jumlahKopi + "\t: Rp " + subtotalKopi);
        System.out.println(
                "Subtotal Indomie\t " + hargaIndomieTelor + " x " + jumlahIndomie + "\t: Rp " + subtotalIndomie);
        System.out.println("Total Kotor      \t\t\t\t: Rp " + totalKotor);

        // VARIASI 9: Operator Relasional (Lebih Besar Dari '>')
        // Mengecek apakah total belanja lebih dari Rp 50.000 untuk syarat diskon
        boolean syaratDiskonNominal = totalKotor > 50000;

        // Variabel tambahan untuk mengecek status keanggotaan Warkop
        boolean isMemberWarkop = true;

        // VARIASI 10: Operator Logika AND (&&)
        // Diskon HANYA diberikan JIKA belanja di atas 50rb DAN dia adalah member Warkop
        boolean dapatDiskon = syaratDiskonNominal && isMemberWarkop;

        // Menghitung diskon jika memenuhi syarat (misal diskon Rp 5000)
        int nominalDiskon = 0;
        if (dapatDiskon) {
            nominalDiskon = 5000;
        }

        // VARIASI 11: Operator Aritmatika - Pembagian (/) dan Tipe Casting
        // Menghitung pajak dengan mengalikan total kotor dengan pajakPPN.
        // Karena operasi double dan int menghasilkan double, kita ubah (cast) ke
        // integer.
        int nilaiPajak = (int) (totalKotor * PAJAK_PPN);

        // VARIASI 12: Operator Aritmatika Gabungan (+ dan -)
        // Total akhir = (Total kotor - Diskon) + Pajak
        int totalBersih = (totalKotor - nominalDiskon) + nilaiPajak;

        System.out.println("Diskon           \t\t\t\t: Rp " + nominalDiskon);
        System.out.println("Pajak PPN (11%)  \t\t\t\t: Rp " + nilaiPajak);
        System.out.println("TOTAL BAYAR      \t\t\t\t: Rp " + totalBersih);

        // VARIASI 13: Operator Aritmatika - Pengurangan (-)
        // Menghitung uang kembalian pelanggan
        int uangBayar = 100000;
        int uangKembalian = uangBayar - totalBersih;

        System.out.println("\n--- PEMBAYARAN ---");
        System.out.println("Uang Dibayar     : Rp " + uangBayar);
        System.out.println("Kembalian        : Rp " + uangKembalian);

        // VARIASI 14: Operator Penugasan Gabungan (Compound Assignment '-=')
        // Mengurangi stok barang yang ada di warkop secara langsung.
        // Sama dengan: stokIndomie = stokIndomie - jumlahIndomie;
        int stokIndomieWarkop = 50;
        stokIndomieWarkop -= jumlahIndomie;

        // VARIASI 15: Operator Increment (++) dan Modulo (%)
        // ++ digunakan untuk menambah 1 angka secara otomatis pada nomor antrean.
        // % (Modulo/Sisa Bagi) digunakan untuk mencari tahu apakah dia pelanggan
        // kelipatan ke-10
        int nomorAntreanWarkop = 9;
        nomorAntreanWarkop++; // Sekarang antrean menjadi 10

        boolean dapatGorenganGratis = (nomorAntreanWarkop % 10 == 0);

        System.out.println("\n--- UPDATE SISTEM WARKOP ---");
        System.out.println("Sisa Stok Indomie: " + stokIndomieWarkop + " bungkus");
        System.out.println("Nomor Antrean    : " + nomorAntreanWarkop);

        // Pemanfaatan Operator Logika OR (||) sebagai bonus penjelasan
        // Dapat gorengan gratis jika antrean kelipatan 10 ATAU dia pelanggan member
        if (dapatGorenganGratis || isMemberWarkop) {
            System.out.println("BONUS: Pelanggan berhak mendapat 1 Gorengan Gratis!");
        }

        System.out.println("=========================================");
        System.out.println("      TERIMA KASIH TELAH BERKUNJUNG      ");
        System.out.println("=========================================");
    }
}