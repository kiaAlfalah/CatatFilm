package com.mycompany.sistemfilm.model;

public class FilmDVD extends Film implements DapatDinilai {
    private static final long serialVersionUID = 1L;
    private final String formatFisik;
    private final int hargaBeli;

    public FilmDVD(String judul, String sutradara, int tahunRilis, String formatFisik, int hargaBeli)
            throws InvalidFilmException {
        super(judul, sutradara, tahunRilis);
        if (formatFisik == null || formatFisik.isBlank()) {
            throw new InvalidFilmException("Format fisik DVD wajib diisi.");
        }
        if (hargaBeli <= 0) {
            throw new InvalidFilmException("Harga beli DVD harus lebih dari 0.");
        }
        this.formatFisik = formatFisik.trim();
        this.hargaBeli = hargaBeli;
    }

    @Override
    public String getInfoTeks() {
        return String.format("[DVD] %s | Sutradara: %s | %d | Format: %s (Rp%d)",
                getJudul(), getSutradara(), getTahunRilis(), formatFisik, hargaBeli);
    }

    @Override
    public void tampilkanSyaratNonton() {
        System.out.println("-> Syarat DVD: Membutuhkan pemutar cakram " + formatFisik);
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [RATING DVD] Koleksi fisik \"" + getJudul() + "\" diberi rating " + bintang + "/5.");
    }
}