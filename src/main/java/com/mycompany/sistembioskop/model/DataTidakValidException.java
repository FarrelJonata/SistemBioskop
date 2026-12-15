package com.mycompany.sistembioskop.model;

/** Domain type pada model CineTix. */
public class DataTidakValidException extends Exception {

    public DataTidakValidException(String pesan) {
        super(pesan);
    }
}
