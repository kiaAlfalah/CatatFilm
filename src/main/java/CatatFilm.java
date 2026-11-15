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

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_catatfilm.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);
            
            mesinPembeku.writeObject(this.daftarFilm);
            mesinPembeku.writeObject(this.dataMember);
            
            mesinPembeku.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data film & member berhasil disimpan (Serialization) ke Harddisk!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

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
            System.out.println("-> [SYSTEM LOG] Data sebelumnya berhasil dimuat ulang (Deserialization) dari penyimpanan!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

  
    public void bacaLogTransaksi() {
        System.out.println("\n--- Riwayat Log Nonton (File .txt) ---");
        try {
            File fileLog = new File("log_nonton.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada catatan transaksi menonton.");
                return;
            }
            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log: " + e.getMessage());
        }
    }
}