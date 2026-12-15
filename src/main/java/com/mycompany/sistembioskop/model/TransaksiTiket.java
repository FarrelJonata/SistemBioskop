package com.mycompany.sistembioskop.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Domain type pada model CineTix. */
public class TransaksiTiket {
    public static final String FILE_LOG = "log_transaksi.txt";

    private static int totalTiketTerjual = 0;
    private static double totalPendapatan = 0;

    public static int getTotalTiketTerjual() { return totalTiketTerjual; }
    public static double getTotalPendapatan() { return totalPendapatan; }

    public static void setStatistik(int tiket, double pendapatan) {
        totalTiketTerjual = tiket;
        totalPendapatan = pendapatan;
    }

    public static void tulisLog(String pesan) {
        try (FileWriter pipaTulis = new FileWriter(FILE_LOG, true)) {
            pipaTulis.write(pesan + System.lineSeparator());
        } catch (IOException e) {
            throw new IllegalStateException("Gagal menulis log transaksi.", e);
        }
    }

    public static void prosesBeli(Member pembeli, Film film, int banyak) {
        System.out.println(prosesBeliTeks(pembeli, film, banyak, ""));
    }

    public static void prosesBeli(Member pembeli, Film film, int banyak, String kodePromo) {
        System.out.println(prosesBeliTeks(pembeli, film, banyak, kodePromo));
    }

    public static String prosesBeliTeks(Member pembeli, Film film, int banyak, String kodePromo) {
        if (pembeli == null || film == null || banyak < 1 || banyak > 10) {
            throw new IllegalArgumentException("Data transaksi tidak valid.");
        }
        double diskon = 0;
        String infoPromo = "";
        if (kodePromo != null && !kodePromo.trim().isEmpty()) {
            if (kodePromo.trim().equalsIgnoreCase("HEMAT10")) {
                diskon = film.hitungHargaTiket(banyak) * 0.10;
                infoPromo = "Kode promo HEMAT10 diterapkan (diskon 10%)." + System.lineSeparator() + System.lineSeparator();
            } else {
                infoPromo = "Kode promo tidak valid, tidak ada diskon." + System.lineSeparator() + System.lineSeparator();
            }
        }

        double subtotal = film.hitungHargaTiket(banyak);
        double total = subtotal - diskon;
        int poinDidapat = banyak * 10;

        totalTiketTerjual += banyak;
        totalPendapatan += total;
        pembeli.tambahPoin(poinDidapat);

        StringBuilder struk = new StringBuilder(infoPromo);
        struk.append(String.format("========== STRUK PEMBELIAN ==========%n"));
        struk.append(String.format("Pembeli      : %s (%s)%n", pembeli.getNama(), pembeli.getId()));
        struk.append(String.format("Film         : %s%n", film.getJudul()));
        struk.append(String.format("Jenis        : %s%n", film.getJenis()));
        struk.append(String.format("Fasilitas    : %s%n", film.getFasilitas()));
        struk.append(String.format("Harga/tiket  : %s%n", Film.formatRupiah(film.hitungHargaTiket())));
        struk.append(String.format("Jumlah tiket : %d%n", banyak));
        struk.append(String.format("Subtotal     : %s%n", Film.formatRupiah(subtotal)));
        struk.append(String.format("Diskon       : %s%n", Film.formatRupiah(diskon)));
        struk.append(String.format("TOTAL BAYAR  : %s%n", Film.formatRupiah(total)));
        struk.append(String.format("Poin didapat : +%d (total poin %d)%n", poinDidapat, pembeli.getPoin()));
        struk.append(String.format("=====================================%n"));
        struk.append("[STATUS] Transaksi berhasil diproses.");

        String waktu = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        tulisLog("[" + waktu + "] " + pembeli.getId() + " (" + pembeli.getNama() + ") membeli "
                + banyak + " tiket " + film.getJenis() + " \"" + film.getJudul()
                + "\" | Total " + Film.formatRupiah(total));

        return struk.toString();
    }
}
