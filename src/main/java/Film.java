import java.io.Serializable;
import java.time.LocalDate;

public abstract class Film implements Serializable {
    private static final long serialVersionUID = 1L;
    private String judul;
    private String sutradara;
    private int tahunRilis;

    // Metadata tambahan Form Input Pertemuan 14
    private String genre = "Umum";
    private LocalDate tanggalCatat = LocalDate.now();
    private String catatan = "-";
    private boolean favorit = false;

    public static int totalFilmDibuat = 0;

    public Film(String judul, String sutradara, int tahunRilis) throws InvalidFilmException {
        if (judul == null || judul.trim().isEmpty()) {
            throw new InvalidFilmException("Judul film tidak boleh kosong!");
        }
        this.judul = judul;
        this.sutradara = sutradara;
        setTahunRilis(tahunRilis);
        totalFilmDibuat++;
    }

    public String getJudul() { return judul; }
    public String getSutradara() { return sutradara; }
    public int getTahunRilis() { return tahunRilis; }

    public void setTahunRilis(int tahunRilis) throws InvalidFilmException {
        if (tahunRilis < 1888 || tahunRilis > 2026) {
            throw new InvalidFilmException("Tahun rilis harus berada di antara 1888 dan 2026!");
        }
        this.tahunRilis = tahunRilis;
    }

    public String getGenre() { return (genre == null) ? "Umum" : genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public LocalDate getTanggalCatat() { return tanggalCatat; }
    public void setTanggalCatat(LocalDate tanggalCatat) { this.tanggalCatat = tanggalCatat; }

    public String getCatatan() { return (catatan == null || catatan.isBlank()) ? "-" : catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public boolean isFavorit() { return favorit; }
    public void setFavorit(boolean favorit) { this.favorit = favorit; }

    public void tampilkanInfo() {
        System.out.printf("Judul: %-20s | Sutradara: %-15s | Tahun: %d%n", judul, sutradara, tahunRilis);
    }

    public String getInfoTeks() {
        return String.format("Judul: %s | Sutradara: %s | Tahun: %d", judul, sutradara, tahunRilis);
    }

    public String getDetailLengkap() {
        String tgl = (tanggalCatat != null) ? tanggalCatat.toString() : "-";
        String fav = favorit ? "Ya (Koleksi Favorit)" : "Tidak";
        return getInfoTeks()
                + "\nGenre         : " + getGenre()
                + "\nTanggal Catat : " + tgl
                + "\nFavorit       : " + fav
                + "\nCatatan/Ulasan: " + getCatatan();
    }

    public void caraNonton() { System.out.println("Menonton film secara umum."); }
    public abstract void tampilkanSyaratNonton();
}