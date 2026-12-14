package com.mycompany.sistemfilm.model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Repository Model utama yang mengelola daftar {@link Film}, {@link Member},
 * aturan validasi domain, serta persistensi data berbasis File I/O (.dat dan .txt).
 *
 * @author Ghulaman Zakia Al Falah
 * @version 2.0
 */
public class CatatFilm {
    private static final String DEFAULT_FILE_DB = "data_catatfilm.dat";
    private static final String DEFAULT_FILE_LOG = TransaksiNonton.DEFAULT_FILE_LOG;
    private static final int RATING_MINIMAL = 1;
    private static final int RATING_MAKSIMAL = 5;
    private static final int PANJANG_MINIMAL_SISTEM = 3;

    private String namaSistem;
    private final String fileDatabase;
    private final String fileLog;
    private final ServerSistem serverUtama;
    private ArrayList<Film> daftarFilm = new ArrayList<>();
    private HashMap<String, Member> dataMember = new HashMap<>();

    public CatatFilm(String namaSistem) {
        this(namaSistem, DEFAULT_FILE_DB, DEFAULT_FILE_LOG);
    }

    public CatatFilm(String namaSistem, String fileDatabase, String fileLog) {
        this.namaSistem = namaSistem;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.serverUtama = new ServerSistem("Server-CatatFilm-01");
    }

    public void bukaSistem() { serverUtama.cekServer(); }
    public String getNamaSistem() { return namaSistem; }

    public void setNamaSistem(String namaSistem) {
        if (namaSistem == null || namaSistem.trim().length() < PANJANG_MINIMAL_SISTEM) {
            throw new IllegalArgumentException("Nama sistem minimal " + PANJANG_MINIMAL_SISTEM + " karakter.");
        }
        this.namaSistem = namaSistem.trim();
    }

    public int getJumlahFilm() { return daftarFilm.size(); }
    public int getJumlahMember() { return dataMember.size(); }

    public Film getFilmInt(int index) {
        if (index < 0 || index >= daftarFilm.size()) {
            throw new IndexOutOfBoundsException("Indeks film tidak valid.");
        }
        return daftarFilm.get(index);
    }

    /**
     * Mengembalikan daftar film dalam bentuk read-only untuk menjaga enkapsulasi.
     *
     * @return {@link List} film yang tidak dapat dimodifikasi langsung dari luar Model
     */
    public List<Film> getDaftarFilm() {
        return Collections.unmodifiableList(daftarFilm);
    }

    /**
     * Mengembalikan daftar member dalam bentuk read-only.
     *
     * @return {@link List} member terdaftar
     */
    public List<Member> getDaftarMember() {
        return Collections.unmodifiableList(new ArrayList<>(dataMember.values()));
    }

    public void tambahFilm(Film filmBaru) throws InvalidFilmException {
        if (filmBaru == null) {
            throw new InvalidFilmException("Objek film tidak boleh null.");
        }
        daftarFilm.add(filmBaru);
    }

    public void hapusFilm(int index) {
        if (index < 0 || index >= daftarFilm.size()) {
            throw new IndexOutOfBoundsException("Indeks film tidak valid.");
        }
        daftarFilm.remove(index);
        Film.totalFilmDibuat = daftarFilm.size();
    }

    public Film cariFilmObjek(String judul) throws InvalidFilmException {
        if (judul == null || judul.isBlank()) {
            throw new InvalidFilmException("Judul pencarian tidak boleh kosong.");
        }
        for (Film f : daftarFilm) {
            if (f.getJudul().equalsIgnoreCase(judul.trim())) {
                return f;
            }
        }
        throw new InvalidFilmException("Film dengan judul \"" + judul + "\" tidak terdaftar di sistem.");
    }

    public void tambahMember(Member memberBaru) {
        if (memberBaru == null) {
            throw new IllegalArgumentException("Objek member tidak boleh null.");
        }
        if (dataMember.containsKey(memberBaru.getIdMember())) {
            throw new IllegalArgumentException("ID Member " + memberBaru.getIdMember() + " sudah terdaftar (duplikasi).");
        }
        dataMember.put(memberBaru.getIdMember(), memberBaru);
    }

    public void beriRatingFilm(int index, int bintang) {
        if (bintang < RATING_MINIMAL || bintang > RATING_MAKSIMAL) {
            throw new IllegalArgumentException("Rating harus bernilai antara " + RATING_MINIMAL + " hingga " + RATING_MAKSIMAL + ".");
        }
        Film target = getFilmInt(index);
        if (!(target instanceof DapatDinilai)) {
            throw new IllegalStateException("Film \"" + target.getJudul() + "\" tidak mendukung fitur rating.");
        }
        ((DapatDinilai) target).beriRating(bintang);
    }

    public void unduhFilm(int index) {
        Film target = getFilmInt(index);
        if (!(target instanceof DapatDiunduh)) {
            throw new IllegalStateException("Film \"" + target.getJudul() + "\" tidak mendukung fitur unduh offline.");
        }
        ((DapatDiunduh) target).prosesUnduh();
    }

    /**
     * Memvalidasi keanggotaan dan mencatat aktivitas menonton ke berkas log teks.
     *
     * @param idMember      ID member terdaftar
     * @param indexFilm     indeks film yang ditonton
     * @param tanggalNonton tanggal menonton
     * @return ringkasan struk catatan menonton
     * @throws IOException              jika gagal menulis ke berkas log
     * @throws IllegalArgumentException jika ID member belum terdaftar atau input kosong
     */
    public String catatAktivitasNonton(String idMember, int indexFilm, LocalDate tanggalNonton) throws IOException {
        if (idMember == null || idMember.isBlank() || tanggalNonton == null) {
            throw new IllegalArgumentException("ID Member dan tanggal menonton wajib diisi.");
        }
        Member m = dataMember.get(idMember.trim());
        if (m == null) {
            throw new IllegalArgumentException("ID Member \"" + idMember + "\" belum terdaftar.");
        }
        return TransaksiNonton.catatTransaksi(m, getFilmInt(indexFilm), tanggalNonton, fileLog);
    }

    /**
     * Menyimpan seluruh daftar film dan member ke berkas biner (.dat).
     *
     * @throws IOException jika terjadi kegagalan penulisan berkas
     */
    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            out.writeObject(daftarFilm);
            out.writeObject(dataMember);
        }
    }

    /**
     * Memuat ulang daftar film dan member dari berkas biner (.dat).
     *
     * @throws IOException            jika berkas gagal dibaca
     * @throws ClassNotFoundException jika definisi kelas serialisasi tidak cocok
     */
    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File file = new File(fileDatabase);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            daftarFilm = (ArrayList<Film>) in.readObject();
            dataMember = (HashMap<String, Member>) in.readObject();
            Film.totalFilmDibuat = daftarFilm.size();
        }
    }

    public String bacaLogNontonTeks() {
        File berkasLog = new File(fileLog);
        if (!berkasLog.exists()) {
            return "Belum ada riwayat menonton pada " + fileLog + ".";
        }
        StringBuilder sb = new StringBuilder();
        try (Scanner sc = new Scanner(berkasLog)) {
            while (sc.hasNextLine()) {
                sb.append(sc.nextLine()).append("\n");
            }
        } catch (FileNotFoundException e) {
            return "Gagal membaca file log: " + e.getMessage();
        }
        return sb.toString();
    }
}