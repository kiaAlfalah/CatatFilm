package com.mycompany.sistemfilm.model;

public class FilmBioskop extends Film {
    private static final long serialVersionUID = 1L;
    private final int hargaTiket;
    private final String namaStudio;

    public FilmBioskop(String judul, String sutradara, int tahunRilis, int hargaTiket, String namaStudio)
            throws InvalidFilmException {
        super(judul, sutradara, tahunRilis);
        if (hargaTiket <= 0) {
            throw new InvalidFilmException("Harga tiket bioskop harus lebih dari 0.");
        }
        if (namaStudio == null || namaStudio.isBlank()) {
            throw new InvalidFilmException("Nama studio wajib diisi.");
        }
        this.hargaTiket = hargaTiket;
        this.namaStudio = namaStudio.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Bioskop] %s | Sutradara: %s | %d | Studio: %s (Rp%d)",
                getJudul(), getSutradara(), getTahunRilis(), namaStudio, hargaTiket);
    }

    @Override
    public void tampilkanSyaratNonton() {
        System.out.println("-> Syarat Bioskop: Wajib menunjukkan e-ticket di pintu " + namaStudio);
    }
}