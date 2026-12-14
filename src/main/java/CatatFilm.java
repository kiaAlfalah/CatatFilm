import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class CatatFilm {
    private String namaSistem;
    private ServerSistem serverUtama;
    private ArrayList<Film> daftarFilm;
    private HashMap<String, Member> dataMember;

    public CatatFilm(String namaSistem) {
        this.namaSistem = namaSistem;
        this.serverUtama = new ServerSistem("Server-CatatFilm-01");
        this.daftarFilm = new ArrayList<>();
        this.dataMember = new HashMap<>();
    }

    public void bukaSistem() {
        System.out.println("\n*** Memuat sistem " + this.namaSistem + " ***");
        serverUtama.cekServer();
    }

    // --- 1. OBJECT SERIALIZATION (SIMPAN DATA OBJEK KE .DAT) ---
    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_catatfilm.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarFilm);
            mesinPembeku.writeObject(this.dataMember);

            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke data_catatfilm.dat!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    // --- 2. OBJECT DESERIALIZATION (MUAT DATA OBJEK DARI .DAT) ---
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_catatfilm.dat");
            if (!cekFile.exists()) return;

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarFilm = (ArrayList<Film>) mesinPembangkit.readObject();
            this.dataMember = (HashMap<String, Member>) mesinPembangkit.readObject();

            Film.totalFilmDibuat = this.daftarFilm.size();

            mesinPembangkit.close();
            System.out.println("-> [SYSTEM LOG] Data lama berhasil dimuat ulang (Deserialization) dari penyimpanan!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    // --- 3. FILE I/O READ (MEMBACA FILE TEKS LOG) ---
    public void bacaLogNonton() {
        System.out.println("\n--- Riwayat Log Menonton (log_nonton.txt) ---");
        try {
            File fileLog = new File("log_nonton.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada riwayat aktivitas menonton.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log.");
        }
    }

    // --- PENGELOLAAN DATA ---
    public void tambahFilm(Film f) {
        daftarFilm.add(f);
        System.out.println("Sukses! Film ditambahkan. (Total: " + daftarFilm.size() + ")");
    }

    public void lihatSemuaFilm() {
        if (daftarFilm.isEmpty()) {
            System.out.println("Belum ada koleksi film.");
            return;
        }
        for (int i = 0; i < daftarFilm.size(); i++) {
            System.out.print((i + 1) + ". ");
            daftarFilm.get(i).tampilkanInfo();
        }
    }

    public void cariFilm(String judul) throws InvalidFilmException {
        System.out.println("Mencari film: " + judul);
        boolean ditemukan = false;
        for (Film f : daftarFilm) {
            if (f.getJudul().equalsIgnoreCase(judul)) {
                f.tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new InvalidFilmException("Gagal: Film berjudul '" + judul + "' tidak terdaftar!");
        }
    }

    public void tambahMember(Member m) {
        dataMember.put(m.getIdMember(), m);
        System.out.println("Berhasil menambahkan member!");
    }

    public void cariMember(String id) {
        if (dataMember.containsKey(id)) {
            System.out.println("Ditemukan! Nama: " + dataMember.get(id).getNama());
        } else {
            System.out.println("Member dengan ID tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaMember() {
        System.out.println("Total Member: " + dataMember.size());
        for (Member m : dataMember.values()) {
            System.out.println("- ID: " + m.getIdMember() + " | Nama: " + m.getNama());
        }
    }

    public Member getMember(String id) { return dataMember.get(id); }
    public Film getFilmInt(int index) { return daftarFilm.get(index); }
    public int getJumlahFilm() { return daftarFilm.size(); }

    // --- METHOD HELPER GUI JAVAFX (MODUL 13) ---
    public String getNamaSistem() {
        return this.namaSistem;
    }

    public int getJumlahMember() {
        return this.dataMember.size();
    }

    public String getSemuaFilmTeks() {
        if (daftarFilm.isEmpty()) {
            return "Belum ada koleksi film yang tersimpan di CatatFILM.";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < daftarFilm.size(); i++) {
            sb.append(i + 1).append(". ")
              .append(daftarFilm.get(i).getInfoTeks())
              .append("\n");
        }
        return sb.toString();
    }

    public String cariFilmLiveTeks(String kataKunci) {
        if (kataKunci == null || kataKunci.trim().isEmpty()) {
            return getSemuaFilmTeks();
        }
        StringBuilder sb = new StringBuilder();
        int nomor = 1;
        for (Film f : daftarFilm) {
            if (f.getJudul().toLowerCase().contains(kataKunci.trim().toLowerCase())) {
                sb.append(nomor++).append(". ")
                  .append(f.getInfoTeks())
                  .append("\n");
            }
        }
        if (sb.length() == 0) {
            return "Tidak ada film yang cocok dengan kata kunci: \"" + kataKunci + "\"";
        }
        return sb.toString();
    }
}