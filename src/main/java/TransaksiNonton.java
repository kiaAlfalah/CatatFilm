import java.io.FileWriter;
import java.io.IOException;

public class TransaksiNonton {

    public static void prosesNonton(Member member, Film film) {
        System.out.println("\n===== TIKET / AKSES NONTON =====");
        System.out.println("Penonton  : " + member.getNama() + " (ID: " + member.getIdMember() + ")");
        System.out.println("Film      : " + film.getJudul());
        System.out.println("Status    : Akses diberikan.");

        film.caraNonton();
        System.out.println("================================");
        try {
            FileWriter pipaTulis = new FileWriter("log_nonton.txt", true);
            String log = "Penonton: " + member.getNama() + " (" + member.getIdMember() + ") | Menonton: " + film.getJudul() + "\n";
            pipaTulis.write(log);
            pipaTulis.close();
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log transaksi. " + e.getMessage());
        }
    }
}