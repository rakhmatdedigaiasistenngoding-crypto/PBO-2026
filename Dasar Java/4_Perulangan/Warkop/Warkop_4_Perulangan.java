import java.util.Scanner;

public class Warkop_4_Perulangan {
    public static void main(String[] args) {
        /*
         * ====================================================================================
         * STUDI KASUS 1: SISTEM KASIR WARKOP NUSANTARA (BAB 4: PERULANGAN & ARRAY)
         * ====================================================================================
         * 
         * Referensi Materi: Array (Larik), Perulangan (For, While, Do-While).
         * Relevansi: 
         * Dalam kasir dunia nyata, pelanggan jarang hanya memesan 1 menu. 
         * Biasanya mereka memesan banyak menu sekaligus. Kita membutuhkan struktur 
         * data yang bisa menyimpan banyak pesanan (Array) dan cara untuk mengulang 
         * proses input pesanan tanpa harus menulis kode berulang kali (Perulangan).
         * 
         * Alasan Penggunaan:
         * 1. Array: Untuk menyimpan daftar nama menu, jumlah, dan harga secara terstruktur.
         * 2. For Loop: Sangat efisien untuk perulangan yang jumlahnya sudah diketahui 
         *    (misal: mengulang sebanyak jumlah jenis pesanan).
         * 3. While Loop: Digunakan untuk validasi input. Kita terus meminta input *selama* 
         *    (while) input yang diberikan user salah/bukan angka.
         * 4. Do-While Loop: Digunakan untuk mengulang keseluruhan program transaksi. 
         *    Minimal program berjalan 1 kali (do), lalu ditanya apakah ingin mengulang (while).
         * ====================================================================================
         */

        Scanner input = new Scanner(System.in);
        String lanjutTransaksi; // Variabel untuk menentukan apakah akan mengulang transaksi baru

        // Do-While: Jalankan blok kode di dalam 'do' terlebih dahulu, 
        // lalu cek kondisi di 'while' pada bagian akhir.
        do {
            System.out.println("=============================================");
            System.out.println("    SISTEM KASIR WARKOP NUSANTARA (PRO)      ");
            System.out.println("=============================================");
            
            int jumlahJenisPesanan = 0;
            boolean inputValid = false;

            /*
             * Fungsi & Tujuan: Validasi Input menggunakan While
             * Manfaat & Hasil: Mencegah program *crash* (InputMismatchException) jika 
             * user memasukkan huruf padahal yang diminta adalah angka.
             */
            while (!inputValid) {
                System.out.print("Berapa jenis menu yang ingin dipesan? (Angka): ");
                if (input.hasNextInt()) {
                    jumlahJenisPesanan = input.nextInt();
                    if (jumlahJenisPesanan > 0) {
                        inputValid = true; // Keluar dari loop jika input benar dan > 0
                    } else {
                        System.out.println("Error: Jumlah pesanan harus lebih dari 0!\n");
                    }
                } else {
                    System.out.println("Error: Anda harus memasukkan angka!\n");
                    input.next(); // Membersihkan input yang salah (buffer) dari scanner
                }
            }
            input.nextLine(); // Membersihkan sisa karakter enter/newline

            /*
             * Referensi Materi: Array 1 Dimensi
             * Fungsi & Tujuan: Membuat wadah (array) untuk menampung data pesanan
             * dengan kapasitas sesuai jumlahJenisPesanan yang diinputkan sebelumnya.
             */
            String[] namaPesanan = new String[jumlahJenisPesanan];
            int[] hargaPesanan = new int[jumlahJenisPesanan];
            int[] jumlahBeli = new int[jumlahJenisPesanan];
            int[] subTotal = new int[jumlahJenisPesanan];
            int totalBelanja = 0;

            System.out.println("\n--- SILAKAN INPUT DETAIL PESANAN ---");
            
            /*
             * Referensi Materi: Perulangan For
             * Fungsi & Tujuan: Meminta input untuk setiap pesanan.
             * Sintaks 'for (int i = 0; i < jumlahJenisPesanan; i++)' berarti:
             * Mulai dari i=0, selama i kurang dari jumlah pesanan, jalankan kode, lalu i bertambah 1.
             */
            for (int i = 0; i < jumlahJenisPesanan; i++) {
                System.out.println("Pesanan ke-" + (i + 1) + ":"); // i+1 agar tampilan mulai dari 1, bukan 0
                
                System.out.print("  Nama Menu    : ");
                namaPesanan[i] = input.nextLine(); // Menyimpan nama ke array indeks ke-i

                // Validasi harga menggunakan while loop
                boolean hargaValid = false;
                while (!hargaValid) {
                    System.out.print("  Harga Satuan : Rp ");
                    if (input.hasNextInt()) {
                        hargaPesanan[i] = input.nextInt();
                        if (hargaPesanan[i] >= 0) {
                            hargaValid = true;
                        } else {
                            System.out.println("    Error: Harga tidak boleh negatif!");
                        }
                    } else {
                        System.out.println("    Error: Harga harus berupa angka!");
                        input.next(); // clear buffer
                    }
                }

                // Validasi kuantitas beli menggunakan while loop
                boolean kuantitasValid = false;
                while (!kuantitasValid) {
                    System.out.print("  Jumlah Beli  : ");
                    if (input.hasNextInt()) {
                        jumlahBeli[i] = input.nextInt();
                        if (jumlahBeli[i] > 0) {
                            kuantitasValid = true;
                        } else {
                            System.out.println("    Error: Jumlah beli harus lebih dari 0!");
                        }
                    } else {
                        System.out.println("    Error: Jumlah beli harus berupa angka!");
                        input.next(); // clear buffer
                    }
                }
                input.nextLine(); // Membersihkan newline setelah nextInt

                // Menghitung subtotal untuk pesanan saat ini dan menambahkannya ke total
                subTotal[i] = hargaPesanan[i] * jumlahBeli[i];
                totalBelanja += subTotal[i]; // Sama dengan: totalBelanja = totalBelanja + subTotal[i]
                System.out.println("  Subtotal     : Rp " + subTotal[i] + "\n");
            }

            // Menampilkan Struk Belanja dengan menggunakan For Loop lagi
            System.out.println("=============================================");
            System.out.println("               STRUK PEMBAYARAN              ");
            System.out.println("=============================================");
            System.out.println("No | Nama Menu      | Jml | Harga    | Subtotal");
            System.out.println("---------------------------------------------");
            
            for (int i = 0; i < jumlahJenisPesanan; i++) {
                // Mencetak dengan format sederhana. Di dunia nyata bisa menggunakan printf untuk perataan teks
                System.out.println((i + 1) + "  | " + namaPesanan[i] + " | " + jumlahBeli[i] + "   | Rp " + hargaPesanan[i] + " | Rp " + subTotal[i]);
            }
            System.out.println("---------------------------------------------");
            System.out.println("TOTAL BELANJA                        : Rp " + totalBelanja);

            // Penerapan percabangan untuk diskon
            int diskon = 0;
            if (totalBelanja > 50000) {
                diskon = totalBelanja * 10 / 100; // Diskon 10%
                System.out.println("Diskon (10% krn belanja > 50rb)      : Rp " + diskon);
            }
            
            int totalBayarAkhir = totalBelanja - diskon;
            System.out.println("TOTAL YANG HARUS DIBAYAR             : Rp " + totalBayarAkhir);
            
            // Validasi uang bayar
            int uangBayar = 0;
            boolean bayarValid = false;
            while (!bayarValid) {
                System.out.print("\nMasukkan Nominal Uang Bayar          : Rp ");
                if (input.hasNextInt()) {
                    uangBayar = input.nextInt();
                    if (uangBayar >= totalBayarAkhir) {
                        bayarValid = true;
                    } else {
                        System.out.println("Error: Uang tidak cukup! Kurang Rp " + (totalBayarAkhir - uangBayar));
                    }
                } else {
                    System.out.println("Error: Masukkan angka nominal yang valid!");
                    input.next(); // clear buffer
                }
            }
            input.nextLine(); // clear buffer newline

            int kembalian = uangBayar - totalBayarAkhir;
            System.out.println("KEMBALIAN                            : Rp " + kembalian);
            System.out.println("=============================================");
            System.out.println(" Terima Kasih Telah Nongkrong di Warkop Kami!");
            System.out.println("=============================================\n");

            // Konfirmasi pengulangan transaksi (syarat untuk loop do-while di awal)
            System.out.print("Apakah ada transaksi pelanggan lain? (Y/T): ");
            lanjutTransaksi = input.nextLine();

        } while (lanjutTransaksi.equalsIgnoreCase("Y")); 
        // Selama user menginput 'Y' atau 'y', program akan kembali ke atas (do)
        
        System.out.println("Sistem Kasir Ditutup. Selamat Beristirahat!");
        input.close();
    }
}
