public class FilmBioskop extends Film {
    private int hargaTiket;
    private String studio;

    public FilmBioskop(String judul, String sutradara, int tahunRilis, int hargaTiket, String studio) throws InvalidFilmException {
        super(judul, sutradara, tahunRilis);
        this.hargaTiket = hargaTiket;
        this.studio = studio;
    }

    public int getHargaTiket() { return hargaTiket; }
    public void setHargaTiket(int hargaTiket) { this.hargaTiket = hargaTiket; }

    public String getStudio() { return studio; }
    public void setStudio(String studio) { this.studio = studio; }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Bioskop] Judul: %-15s | Sutradara: %-12s | Tahun: %d | Studio: %s | Tiket: Rp%d%n",
                getJudul(), getSutradara(), getTahunRilis(), this.studio, this.hargaTiket);
    }

    @Override
    public void caraNonton() {
        System.out.println("-> Cara Nonton: Datang ke bioskop pada " + this.studio + " sesuai jadwal tiket.");
    }

    @Override
    public void tampilkanSyaratNonton() {
        System.out.println("-> Syarat Nonton: Wajib memiliki tiket fisik atau e-ticket studio " + this.studio + ".");
    }

    // Method Helper GUI JavaFX (Modul 13)
    @Override
    public String getInfoTeks() {
        return String.format("[Bioskop] %s | Sutradara: %s | Tahun: %d | Studio: %s | Tiket: Rp%d",
                getJudul(), getSutradara(), getTahunRilis(), this.studio, this.hargaTiket);
    }
}