public class Biodata {
    public static void main(String[] args) {
        
        System.out.println("=========================================");
        System.out.println("           PROGRAM BIODATA DIRI          ");
        System.out.println("=========================================\n");

        // 1. Tipe Data String (Teks)
        // String bukan tipe data primitif, melainkan sebuah Class di Java.
        // Digunakan untuk menyimpan teks atau kumpulan karakter.
        String namaLengkap = "Budi Santoso";
        String alamat = "Jl. Merdeka No. 45, Jakarta";
        String pekerjaan = "Software Engineer";

        // 2. Tipe Data Integer (Bilangan Bulat)
        // int adalah tipe data primitif yang paling sering digunakan untuk angka.
        // Range nilainya sekitar -2 milyar hingga 2 milyar.
        int umur = 25;
        int tahunLahir = 2001;

        // 3. Tipe Data Double / Float (Bilangan Desimal)
        // double memiliki presisi ganda (lebih detail di belakang koma) dibanding float.
        // Secara default, desimal di Java dianggap sebagai double.
        double tinggiBadan = 175.5;
        double beratBadan = 68.2;

        // Jika menggunakan float, harus ditambahkan huruf 'f' di belakang angka.
        float nilaiIPK = 3.85f;

        // 4. Tipe Data Character (Karakter Tunggal)
        // char digunakan untuk menyimpan 1 karakter saja dan diapit dengan tanda petik tunggal ('').
        char golonganDarah = 'O';
        char jenisKelamin = 'L'; // L untuk Laki-laki

        // 5. Tipe Data Boolean (Kebenaran / True False)
        // Digunakan untuk kondisi logika. Nilainya hanya bisa 'true' (benar) atau 'false' (salah).
        boolean isMenikah = false;
        boolean isWNI = true;

        // 6. Tipe Data Primitif Lainnya (Byte, Short, Long)
        // byte: Sangat kecil (-128 s/d 127), hemat memori.
        byte jumlahSaudara = 2;
        // short: Lebih besar dari byte, lebih kecil dari int.
        short kodePos = 12345;
        // long: Sangat besar. Tambahkan huruf 'L' di akhir angka.
        long saldoTabungan = 15000000000L; 

        // MENAMPILKAN DATA KE LAYAR (OUTPUT)
        // Menggunakan System.out.println() untuk mencetak dan pindah ke baris baru.
        // Tanda '+' digunakan untuk menggabungkan teks (String concatenation).
        
        System.out.println("Nama Lengkap    : " + namaLengkap);
        System.out.println("Umur            : " + umur + " tahun (Lahir " + tahunLahir + ")");
        System.out.println("Jenis Kelamin   : " + jenisKelamin);
        System.out.println("Golongan Darah  : " + golonganDarah);
        System.out.println("Tinggi Badan    : " + tinggiBadan + " cm");
        System.out.println("Berat Badan     : " + beratBadan + " kg");
        System.out.println("Pekerjaan       : " + pekerjaan);
        System.out.println("Alamat          : " + alamat);
        System.out.println("Kode Pos        : " + kodePos);
        System.out.println("Warga Negara ID?: " + isWNI);
        System.out.println("Status Menikah  : " + isMenikah);
        System.out.println("IPK             : " + nilaiIPK);
        System.out.println("Jumlah Saudara  : " + jumlahSaudara);
        
        System.out.println("\n=========================================");
        System.out.println("          DATA BERHASIL DICETAK          ");
        System.out.println("=========================================");

    }
}
