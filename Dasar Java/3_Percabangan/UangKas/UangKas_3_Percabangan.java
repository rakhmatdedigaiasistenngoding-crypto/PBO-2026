import java.util.Scanner;

public class UangKas_3_Percabangan {
    public static void main(String[] args) {
        // MATERI: PERCABANGAN (If-Else, Validasi Logika Ekstrim)
        // RELEVANSI: Memvalidasi uang yang disetor apakah kurang, pas, atau lebih. Dan memberi denda jika bayar terlambat.
        
        Scanner input = new Scanner(System.in);

        System.out.println("=========================================");
        System.out.println("   SISTEM UANG KAS KELAS (PERCABANGAN)   ");
        System.out.println("=========================================\n");

        System.out.print("Nama Siswa: ");
        String namaSiswa = input.nextLine();

        int nominalWajib = 10000;
        System.out.println("Tagihan Kas Wajib: Rp " + nominalWajib);

        System.out.print("Apakah membayar telat melewati batas tanggal? (y/n): ");
        String telatInput = input.nextLine();

        int denda = 0;
        
        // 1. PERCABANGAN IF TUNGGAL
        // Fungsi: Hanya dieksekusi JIKA kondisinya benar. Jika salah, ya biarkan denda tetap 0.
        // Alasan: Denda hanya dikenakan khusus bagi yang menjawab 'y' atau 'Y'.
        if (telatInput.equalsIgnoreCase("y")) {
            denda = 2000;
            System.out.println("Peringatan: Dikenakan denda keterlambatan Rp 2.000");
        }

        int totalTagihan = nominalWajib + denda;

        System.out.print("Masukkan nominal uang yang disetor: Rp ");
        if (!input.hasNextInt()) {
            System.out.println("Pembatalan: Anda memasukkan format yang salah (bukan angka).");
            return;
        }
        int uangDisetor = input.nextInt();

        System.out.println("\n--- HASIL PROSES ---");
        
        // 2. PERCABANGAN KONDISI EKSTRIM (Validasi Logika Negatif)
        // Fungsi: Menolak jika uang yang disetor bernilai minus (ngutang ke bendahara).
        if (uangDisetor < 0) {
            System.out.println("ERROR: Uang disetor tidak boleh minus!");
        } 
        // 3. PERCABANGAN IF - ELSE IF - ELSE
        // Fungsi: Mengecek 3 kemungkinan mutlak: Uang Kurang, Uang Pas, atau Uang Lebih (Masuk Tabungan Kelas).
        else if (uangDisetor < totalTagihan) {
            int sisaTunggakan = totalTagihan - uangDisetor;
            System.out.println("Status: BELUM LUNAS.");
            System.out.println("Catatan: Uang kurang Rp " + sisaTunggakan + " untuk melunasi tagihan + denda.");
        } else if (uangDisetor == totalTagihan) {
            System.out.println("Status: LUNAS (Pas).");
            System.out.println("Catatan: Pembayaran beres tidak ada kembalian/sisa.");
        } else {
            int kelebihanUang = uangDisetor - totalTagihan;
            System.out.println("Status: LUNAS (Berlebih).");
            System.out.println("Catatan: Ada kelebihan uang Rp " + kelebihanUang + ". Kelebihan ini otomatis masuk ke Uang Tabungan Kelas / Infaq.");
        }

        input.close();
    }
}
