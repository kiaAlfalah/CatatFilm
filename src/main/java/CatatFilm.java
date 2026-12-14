import java.io.*;
import java.util.*;

public class CatatFilm {
    private String namaSistem;
    private ServerSistem serverUtama;
    private ArrayList<Film> daftarFilm = new ArrayList<>();
    private HashMap<String, Member> dataMember = new HashMap<>();

    public CatatFilm(String namaSistem) {
        this.namaSistem = namaSistem;
        this.serverUtama = new ServerSistem("Server-CatatFilm-01");
    }

    public void bukaSistem() { serverUtama.cekServer(); }
    public String getNamaSistem() { return namaSistem; }
    public void setNamaSistem(String namaSistem) { this.namaSistem = namaSistem; }

    public void simpanDataKeFile() {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream("data_catatfilm.dat"))) {
            out.writeObject(daftarFilm);
            out.writeObject(dataMember);
        } catch (IOException e) {
            System.out.println("[ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        File file = new File("data_catatfilm.dat");
        if (!file.exists()) return;
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            daftarFilm = (ArrayList<Film>) in.readObject();
            dataMember = (HashMap<String, Member>) in.readObject();
            Film.totalFilmDibuat = daftarFilm.size();
        } catch (Exception e) {
            System.out.println("[ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void tambahFilm(Film f) { daftarFilm.add(f); }
    public Film getFilmInt(int index) { return daftarFilm.get(index); }
    public int getJumlahFilm() { return daftarFilm.size(); }
    public ArrayList<Film> getDaftarFilm() { return daftarFilm; }

    public void hapusFilm(int index) {
        daftarFilm.remove(index);
        Film.totalFilmDibuat = daftarFilm.size();
    }

    public Film cariFilmObjek(String judul) throws InvalidFilmException {
        for (Film f : daftarFilm) {
            if (f.getJudul().equalsIgnoreCase(judul.trim())) return f;
        }
        throw new InvalidFilmException("Film dengan judul \"" + judul + "\" tidak terdaftar di sistem.");
    }

    public void tambahMember(Member m) { dataMember.put(m.getIdMember(), m); }
    public Member getMember(String id) { return dataMember.get(id); }
    public boolean isMemberTerdaftar(String id) { return dataMember.containsKey(id); }
    public int getJumlahMember() { return dataMember.size(); }
    public ArrayList<Member> getDaftarMember() { return new ArrayList<>(dataMember.values()); }

    public String bacaLogNontonTeks() {
        File fileLog = new File("log_nonton.txt");
        if (!fileLog.exists()) return "Belum ada riwayat menonton pada log_nonton.txt.";
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(fileLog)) {
            while (sc.hasNextLine()) sb.append(sc.nextLine()).append("\n");
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}