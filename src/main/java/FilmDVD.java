public class FilmDVD extends Film {
    private String format;
    private int hargaBeli;

    public FilmDVD(String judul, String sutradara, int tahunRilis, String format, int hargaBeli) throws InvalidFilmException {
        super(judul, sutradara, tahunRilis);
        this.format = format;
        this.hargaBeli = hargaBeli;
    }

    public String getFormat() { return format; }
    public void setFormat(String format) { this.format = format; }

    public int getHargaBeli() { return hargaBeli; }
    public void setHargaBeli(int hargaBeli) { this.hargaBeli = hargaBeli; }

    @Override
    public void tampilkanInfo() {
        System.out.printf("[DVD] Judul: %-15s | Sutradara: %-12s | Tahun: %d | Format: %s | Harga: Rp%d%n",
                getJudul(), getSutradara(), getTahunRilis(), this.format, this.hargaBeli);
    }

    @Override
    public void caraNonton() {
        System.out.println("-> Cara Nonton: Masukkan kepingan " + this.format + " ke dalam player.");
    }

    @Override
    public void tampilkanSyaratNonton() {
        System.out.println("-> Syarat Nonton: Memerlukan perangkat pemutar cakram yang mendukung format " + this.format + ".");
    }

    // Method Helper GUI JavaFX (Modul 13)
    @Override
    public String getInfoTeks() {
        return String.format("[DVD] %s | Sutradara: %s | Tahun: %d | Format: %s | Harga: Rp%d",
                getJudul(), getSutradara(), getTahunRilis(), this.format, this.hargaBeli);
    }
}