package com.mycompany.sistemfilm.model;

import java.io.Serializable;

public class Member implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String POLA_ID = "\\d{6,10}";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";
    private static final int PANJANG_MINIMAL_NAMA = 3;

    private final String idMember;
    private final String nama;
    private final String email;

    public Member(String idMember, String nama) {
        this(idMember, nama, "-", false);
    }

    public Member(String idMember, String nama, String email) {
        this(idMember, nama, email, true);
    }

    private Member(String idMember, String nama, String email, boolean validasiEmail) {
        if (idMember == null || !idMember.trim().matches(POLA_ID)) {
            throw new IllegalArgumentException("ID Member harus terdiri dari 6-10 digit angka.");
        }
        if (nama == null || nama.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama member minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
        if (validasiEmail && (email == null || !email.trim().matches(POLA_EMAIL))) {
            throw new IllegalArgumentException("Format email tidak valid (contoh: nama@email.com).");
        }
        this.idMember = idMember.trim();
        this.nama = nama.trim();
        this.email = (email == null || email.isBlank()) ? "-" : email.trim();
    }

    public String getIdMember() { return idMember; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
}