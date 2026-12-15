package com.mycompany.sistembioskop.model;

/** Domain type pada model CineTix. */
public class DataTidakDitemukanException extends Exception {

    public DataTidakDitemukanException(String pesan) {
        super(pesan);
    }
}
