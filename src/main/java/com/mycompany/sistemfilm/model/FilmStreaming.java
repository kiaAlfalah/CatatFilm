package com.mycompany.sistemfilm.model;

public class FilmStreaming extends Film implements DapatDinilai, DapatDiunduh {
    private static final long serialVersionUID = 1L;
    private final String platform;
    private final String resolusi;

    public FilmStreaming(String judul, String sutradara, int tahunRilis, String platform, String resolusi)
            throws InvalidFilmException {
        super(judul, sutradara, tahunRilis);
        if (platform == null || platform.isBlank()) {
            throw new InvalidFilmException("Nama platform wajib diisi.");
        }
        if (resolusi == null || resolusi.isBlank()) {
            throw new InvalidFilmException("Resolusi video wajib diisi.");
        }
        this.platform = platform.trim();
        this.resolusi = resolusi.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[Streaming] %s | Sutradara: %s | %d | %s (%s)",
                getJudul(), getSutradara(), getTahunRilis(), platform, resolusi);
    }

    @Override
    public void tampilkanSyaratNonton() {
        System.out.println("-> Syarat Streaming: Login akun aktif pada platform " + platform);
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [RATING STREAMING] \"" + getJudul() + "\" diberi rating " + bintang + "/5.");
    }

    @Override
    public void prosesUnduh() {
        System.out.println("-> [UNDUH OFFLINE] Mengunduh \"" + getJudul() + "\" kualitas " + resolusi + "...");
    }
}