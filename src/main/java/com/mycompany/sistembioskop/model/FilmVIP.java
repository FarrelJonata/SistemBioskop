package com.mycompany.sistembioskop.model;

/** Domain type pada model CineTix. */
public class FilmVIP extends Film implements DapatDipesan {
    private static final long serialVersionUID = 1L;

    private double biayaLayanan;
    private String jenisKursi;

    public FilmVIP(String judul, String genre, int durasiMenit,
                   double hargaDasar, double biayaLayanan, String jenisKursi) throws DataTidakValidException {
        super(judul, genre, durasiMenit, hargaDasar);
        this.setBiayaLayanan(biayaLayanan);
        this.setJenisKursi(jenisKursi);
    }

    public double getBiayaLayanan() { return biayaLayanan; }
    public String getJenisKursi() { return jenisKursi; }

    public void setBiayaLayanan(double biayaLayanan) throws DataTidakValidException {
        if (biayaLayanan < 0) {
            throw new DataTidakValidException("Biaya layanan tidak boleh negatif.");
        }
        this.biayaLayanan = biayaLayanan;
    }

    public void setJenisKursi(String jenisKursi) throws DataTidakValidException {
        if (jenisKursi == null || jenisKursi.trim().isEmpty()) {
            throw new DataTidakValidException("Jenis kursi tidak boleh kosong.");
        }
        this.jenisKursi = jenisKursi.trim();
    }

    @Override
    public String getJenis() {
        return "VIP";
    }

    @Override
    public String getFasilitas() {
        return "Kursi " + jenisKursi + ", gratis snack dan minuman";
    }

    @Override
    public void tampilkanAturanTayang() {
        System.out.println("-> [ATURAN TAYANG] Kursi " + jenisKursi + ", masuk lewat lounge VIP, snack dan minuman gratis.");
    }

    @Override
    public void pesanKursi(String nomorKursi) {
        System.out.println("-> [RESERVASI] Kursi VIP " + jenisKursi + " nomor " + nomorKursi + " berhasil dipesan, pelayan akan mengantar snack.");
    }

    @Override
    public double hitungHargaTiket() {
        return super.hitungHargaTiket() + biayaLayanan;
    }

    @Override
    public String getDetailTeks() {
        return "Kursi " + jenisKursi + ", layanan " + formatRupiah(biayaLayanan);
    }

    @Override
    public void tampilkanInfo() {
        super.tampilkanInfo();
        System.out.println(getDetailTeks());
    }
}
