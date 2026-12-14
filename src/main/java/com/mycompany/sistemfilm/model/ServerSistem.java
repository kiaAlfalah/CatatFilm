package com.mycompany.sistemfilm.model;

import java.io.Serializable;

public class ServerSistem implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String namaServer;

    public ServerSistem(String namaServer) {
        this.namaServer = namaServer;
    }

    public void cekServer() {
        System.out.println("-> [" + namaServer + "] Status: ONLINE & siap menerima koneksi.");
    }
}