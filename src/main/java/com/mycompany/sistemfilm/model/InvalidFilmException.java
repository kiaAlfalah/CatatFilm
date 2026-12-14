package com.mycompany.sistemfilm.model;

public class InvalidFilmException extends Exception {
    public InvalidFilmException(String pesan) {
        super(pesan);
    }
}