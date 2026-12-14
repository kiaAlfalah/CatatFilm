import java.io.Serializable;

public abstract class Film implements Serializable {
    private static final long serialVersionUID = 1L;
    private String judul;
    private String sutradara;
    private int tahunRilis;

    public static int totalFilmDibuat = 0;

    public Film(String judul, String sutradara, int tahunRilis) throws InvalidFilmException {
        if (judul == null || judul.trim().isEmpty()) {
            throw new InvalidFilmException("GAGAL: Judul film tidak boleh kosong!");
        }
        this.judul = judul;
        this.sutradara = sutradara;
        setTahunRilis(tahunRilis);
        totalFilmDibuat++;
    }

    public String getJudul() { return this.judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getSutradara() { return this.sutradara; }
    public void setSutradara(String sutradara) { this.sutradara = sutradara; }

    public int getTahunRilis() { return this.tahunRilis; }

    public void setTahunRilis(int tahunRilis) throws InvalidFilmException {
        if (tahunRilis < 1800) {
            throw new InvalidFilmException("GAGAL: Tahun rilis tidak valid! Harus di atas tahun 1800.");
        }
        this.tahunRilis = tahunRilis;
    }

    public void tampilkanInfo() {
        System.out.printf("Judul: %-20s | Sutradara: %-15s | Tahun: %d%n", this.judul, this.sutradara, this.tahunRilis);
    }

    public void caraNonton() {
        System.out.println("Menonton film secara umum.");
    }

    public abstract void tampilkanSyaratNonton();

    // Method Helper GUI JavaFX (Modul 13)
    public String getInfoTeks() {
        return String.format("Judul: %s | Sutradara: %s | Tahun: %d",
                this.judul, this.sutradara, this.tahunRilis);
    }
}