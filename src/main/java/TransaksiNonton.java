import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiNonton {
    public static void catatNonton(Member member, Film film) {
        catatNontonGUI(member, film, LocalDate.now());
    }

    public static String catatNontonGUI(Member member, Film film, LocalDate tanggalNonton) {
        StringBuilder struk = new StringBuilder();
        struk.append("Member  : ").append(member.getNama()).append(" (ID: ").append(member.getIdMember()).append(")\n");
        struk.append("Film    : ").append(film.getJudul()).append(" [").append(film.getGenre()).append("]\n");
        struk.append("Tanggal : ").append(tanggalNonton).append("\n");

        if (film instanceof DapatDiunduh) {
            struk.append("Mode    : Streaming / Tersedia mode unduh offline.");
        } else {
            struk.append("Mode    : Penayangan Bioskop / Pemutaran Fisik.");
        }

        try (FileWriter writer = new FileWriter("log_nonton.txt", true)) {
            writer.write("[" + tanggalNonton + "] Member: " + member.getNama()
                    + " (" + member.getIdMember() + ") | Film: " + film.getJudul() + "\n");
        } catch (IOException e) {
            struk.append("\n[Peringatan Log] Gagal menulis log_nonton.txt: ").append(e.getMessage());
        }
        return struk.toString();
    }
}