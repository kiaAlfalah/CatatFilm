package com.mycompany.sistemfilm.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas abstrak induk yang merepresentasikan entitas dasar film dalam sistem.
 *
 * @author Ghulaman Zakia Al Falah
 * @version 2.0
 */
public abstract class Film implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final int TAHUN_RILIS_MINIMAL = 1888;
    public static final int TAHUN_RILIS_MAKSIMAL = 2026;

    private final String judul;
    private final String sutradara;
    private int tahunRilis;
    private String genre = "Umum";
    private LocalDate tanggalCatat = LocalDate.now();
    private String catatan = "-";
    private boolean favorit = false;

    public static int totalFilmDibuat = 0;

    public Film(String judul, String sutradara, int tahunRilis) throws InvalidFilmException {
        if (judul == null || judul.isBlank()) {
            throw new InvalidFilmException("Judul film tidak boleh kosong!");
        }
        if (sutradara == null || sutradara.isBlank()) {
            throw new InvalidFilmException("Nama sutradara tidak boleh kosong!");
        }
        this.judul = judul.trim();
        this.sutradara = sutradara.trim();
        setTahunRilis(tahunRilis);
        totalFilmDibuat++;
    }

    public String getJudul() { return judul; }
    public String getSutradara() { return sutradara; }
    public int getTahunRilis() { return tahunRilis; }

    public void setTahunRilis(int tahunRilis) throws InvalidFilmException {
        if (tahunRilis < TAHUN_RILIS_MINIMAL || tahunRilis > TAHUN_RILIS_MAKSIMAL) {
            throw new InvalidFilmException("Tahun rilis harus antara "
                    + TAHUN_RILIS_MINIMAL + " dan " + TAHUN_RILIS_MAKSIMAL + "!");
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

    public abstract void tampilkanSyaratNonton();
}