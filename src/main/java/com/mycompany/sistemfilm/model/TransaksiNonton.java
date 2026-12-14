package com.mycompany.sistemfilm.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

public class TransaksiNonton {
    public static final String DEFAULT_FILE_LOG = "log_nonton.txt";

    public static String catatTransaksi(Member member, Film film, LocalDate tanggalNonton, String pathLog)
            throws IOException {
        String mode = (film instanceof DapatDiunduh)
                ? "Streaming / Tersedia mode unduh offline."
                : "Penayangan Bioskop / Pemutaran Fisik.";

        String struk = "Member  : " + member.getNama() + " (ID: " + member.getIdMember() + ")\n"
                + "Film    : " + film.getJudul() + " [" + film.getGenre() + "]\n"
                + "Tanggal : " + tanggalNonton + "\n"
                + "Mode    : " + mode;

        try (FileWriter writer = new FileWriter(pathLog, true)) {
            writer.write("[" + tanggalNonton + "] Member: " + member.getNama()
                    + " (" + member.getIdMember() + ") | Film: " + film.getJudul() + "\n");
        }
        return struk;
    }
}