package com.mycompany.sistemfilm.test;

import com.mycompany.sistemfilm.model.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

public class ModelTest {
    public static void main(String[] args) {
        System.out.println("=== MENJALANKAN UNIT & INTEGRATION TEST CATATFILM ===");

        // TC-01 (Positive): Pembuatan objek FilmBioskop valid
        try {
            FilmBioskop f1 = new FilmBioskop("Interstellar", "Christopher Nolan", 2014, 55000, "IMAX 1");
            assert "Interstellar".equals(f1.getJudul()) : "Judul film tidak sesuai";
            System.out.println("[PASS] TC-01: Pembuatan objek FilmBioskop valid.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-01: " + e.getMessage());
        }

        // TC-02 (Negative): Menolak tahun rilis di luar rentang 1888-2026
        try {
            new FilmStreaming("Film Masa Depan", "Anonim", 2099, "Netflix", "4K");
            System.out.println("[FAIL] TC-02: Seharusnya melempar InvalidFilmException.");
        } catch (InvalidFilmException e) {
            System.out.println("[PASS] TC-02: Validasi tahun rilis menolak input di luar batas.");
        }

        // TC-03 (Negative): Menolak format DVD kosong
        try {
            new FilmDVD("Koleksi Klasik", "Sutradara X", 2005, "   ", 120000);
            System.out.println("[FAIL] TC-03: Seharusnya menolak format fisik kosong.");
        } catch (InvalidFilmException e) {
            System.out.println("[PASS] TC-03: Validasi format fisik DVD tepat -> " + e.getMessage());
        }

        // TC-04 (Encapsulation): Daftar film bersifat unmodifiableList
        try {
            CatatFilm model = new CatatFilm("Uji Enkapsulasi", "test_db.dat", "test_log.txt");
            model.tambahFilm(new FilmStreaming("Inception", "Christopher Nolan", 2010, "HBO", "1080p"));
            assert model.getJumlahFilm() == 1 : "Jumlah film seharusnya 1";

            List<Film> readOnly = model.getDaftarFilm();
            readOnly.clear();
            System.out.println("[FAIL] TC-04: Seharusnya melempar UnsupportedOperationException.");
        } catch (UnsupportedOperationException e) {
            System.out.println("[PASS] TC-04: Enkapsulasi unmodifiableList & getJumlahFilm akurat.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-04: " + e.getMessage());
        }

        // TC-05 (Negative): Penolakan duplikasi ID Member di Model
        try {
            CatatFilm model = new CatatFilm("Uji Member", "test_db.dat", "test_log.txt");
            model.tambahMember(new Member("2417051040", "Ghulaman", "ghulaman@email.com"));
            model.tambahMember(new Member("2417051040", "Duplikat", "lain@email.com"));
            System.out.println("[FAIL] TC-05: Seharusnya menolak duplikasi ID Member.");
        } catch (IllegalArgumentException e) {
            System.out.println("[PASS] TC-05: Duplikasi ID Member ditolak di Model.");
        }

        // TC-06 (Integration): Persistensi File I/O (.dat dan .txt)
        String fileDbUji = "test_catatfilm.dat";
        String fileLogUji = "test_nonton.txt";
        try {
            CatatFilm modelSimpan = new CatatFilm("Uji I/O", fileDbUji, fileLogUji);
            modelSimpan.tambahFilm(new FilmBioskop("Dune: Part Two", "Denis Villeneuve", 2024, 60000, "Premiere"));
            modelSimpan.tambahMember(new Member("2417051040", "Ghulaman", "ghulaman@email.com"));
            modelSimpan.catatAktivitasNonton("2417051040", 0, LocalDate.now());
            modelSimpan.simpanDataKeFile();

            CatatFilm modelMuat = new CatatFilm("Uji I/O", fileDbUji, fileLogUji);
            modelMuat.muatDataDariFile();

            Film ditemukan = modelMuat.cariFilmObjek("Dune: Part Two");
            assert ditemukan != null && modelMuat.getJumlahFilm() == 1 : "Film gagal dimuat dari .dat";
            assert modelMuat.getJumlahMember() == 1 : "Member gagal dimuat dari .dat";
            assert modelMuat.bacaLogNontonTeks().contains("2417051040") : "Log menonton tidak tercatat di .txt";
            System.out.println("[PASS] TC-06: Integrasi File I/O (.dat & .txt) berhasil.");
        } catch (Throwable e) {
            System.out.println("[FAIL] TC-06: " + e.getMessage());
        } finally {
            new File(fileDbUji).delete();
            new File(fileLogUji).delete();
        }
    }
}