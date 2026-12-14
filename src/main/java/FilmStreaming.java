public class FilmStreaming extends Film implements DapatDinilai, DapatDiunduh {
    private String platform;
    private String resolusi;

    public FilmStreaming(String judul, String sutradara, int tahunRilis, String platform, String resolusi) throws InvalidFilmException {
        super(judul, sutradara, tahunRilis);
        this.platform = platform;
        this.resolusi = resolusi;
    }

    public String getPlatform() { return platform; }
    public void setPlatform(String platform) { this.platform = platform; }

    public String getResolusi() { return resolusi; }
    public void setResolusi(String resolusi) { this.resolusi = resolusi; }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[Streaming] Judul: %-15s | Sutradara: %-12s | Tahun: %d | Platform: %s (%s)%n",
                getJudul(), getSutradara(), getTahunRilis(), this.platform, this.resolusi);
    }

    @Override
    public void caraNonton() {
        System.out.println("-> Cara Nonton: Buka aplikasi " + this.platform + " dan putar dalam kualitas " + this.resolusi + ".");
    }

    @Override
    public void tampilkanSyaratNonton() {
        System.out.println("-> Syarat Nonton: Memerlukan koneksi internet dan akun berlangganan " + this.platform + ".");
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [RATING] Film streaming '" + getJudul() + "' diberi rating " + bintang + "/5 bintang.");
    }

    @Override
    public void prosesUnduh() {
        System.out.println("-> [UNDUH] Mengunduh film '" + getJudul() + "' untuk ditonton secara offline di " + this.platform + ".");
    }

    // Method Helper GUI JavaFX (Modul 13)
    @Override
    public String getInfoTeks() {
        return String.format("[Streaming] %s | Sutradara: %s | Tahun: %d | %s (%s)",
                getJudul(), getSutradara(), getTahunRilis(), this.platform, this.resolusi);
    }
}