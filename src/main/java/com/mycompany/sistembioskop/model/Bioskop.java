package com.mycompany.sistembioskop.model;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Scanner;
import java.util.List;
import java.nio.file.Path;

/** Model utama yang mengelola film, member, studio, dan persistensi bioskop. */
public class Bioskop {
    public static final String FILE_DATA = "data_bioskop.dat";

    private String nama;
    private Studio studioReguler;
    private Studio studioPremium;
    private ArrayList<Film> daftarFilm;
    private HashMap<String, Member> dataMember;

    public Bioskop(String nama) throws DataTidakValidException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataTidakValidException("Nama bioskop tidak boleh kosong.");
        }
        this.nama = nama.trim();
        this.studioReguler = new Studio("Studio Reguler", 80);
        this.studioPremium = new Studio("Studio Premium", 120);
        this.daftarFilm = new ArrayList<>();
        this.dataMember = new HashMap<>();
    }

    public String getNama() { return nama; }
    public int getJumlahFilm() { return daftarFilm.size(); }
    public int getJumlahMember() { return dataMember.size(); }

    public void bukaBioskop() {
        System.out.println("\n========== " + nama.toUpperCase() + " RESMI DIBUKA ==========");
        System.out.println("Komponen internal bioskop (Composition):");
        studioReguler.tampilkanInfo();
        studioPremium.tampilkanInfo();
        System.out.println("Total kapasitas  : "
                + (studioReguler.getKapasitasKursi() + studioPremium.getKapasitasKursi()) + " kursi");
        System.out.println("Film tayang      : " + daftarFilm.size() + " film");
        System.out.println("Member terdaftar : " + dataMember.size() + " orang");
        System.out.println("=============================================");
    }

    /** Menambahkan film dengan validasi keunikan judul.
     * @param film film yang akan ditambahkan
     * @throws IllegalArgumentException jika film null atau judul sudah terdaftar
     */
    public void tambahFilm(Film film) throws DataTidakValidException {
        if (film == null) {
            throw new DataTidakValidException("Film tidak boleh null.");
        }
        if (adaFilmDenganJudul(film.getJudul())) {
            throw new DataTidakValidException("Film dengan judul tersebut sudah terdaftar.");
        }
        daftarFilm.add(film);
    }

    public boolean adaFilmDenganJudul(String judul) {
        for (Film film : daftarFilm) {
            if (film.getJudul().equalsIgnoreCase(judul.trim())) {
                return true;
            }
        }
        return false;
    }

    public boolean hapusFilm(Film film) {
        return daftarFilm.remove(film);
    }

    public Film getFilm(int nomor) throws DataTidakDitemukanException {
        if (nomor < 1 || nomor > daftarFilm.size()) {
            throw new DataTidakDitemukanException("Film nomor " + nomor + " tidak ada di daftar.");
        }
        return daftarFilm.get(nomor - 1);
    }

    public void lihatSemuaFilm() {
        if (daftarFilm.isEmpty()) {
            System.out.println("\nBelum ada film terdaftar.");
            return;
        }
        cetakHeader();
        for (int i = 0; i < daftarFilm.size(); i++) {
            System.out.printf("%-3d| ", i + 1);
            daftarFilm.get(i).tampilkanInfo();
        }
        cetakGaris();
        System.out.println("Total: " + daftarFilm.size() + " film");
    }

    public void cariFilm(String kataKunci) throws DataTidakDitemukanException {
        boolean ketemu = false;
        for (int i = 0; i < daftarFilm.size(); i++) {
            Film film = daftarFilm.get(i);
            if (film.getJudul().toLowerCase().contains(kataKunci.toLowerCase())) {
                if (!ketemu) cetakHeader();
                System.out.printf("%-3d| ", i + 1);
                film.tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new DataTidakDitemukanException("Film dengan judul \"" + kataKunci + "\" tidak ada.");
        }
        cetakGaris();
    }

    public void cariFilm(String genre, int durasiMaks) throws DataTidakDitemukanException {
        boolean ketemu = false;
        for (int i = 0; i < daftarFilm.size(); i++) {
            Film film = daftarFilm.get(i);
            if (film.getGenre().equalsIgnoreCase(genre.trim())
                    && film.getDurasiMenit() <= durasiMaks) {
                if (!ketemu) cetakHeader();
                System.out.printf("%-3d| ", i + 1);
                film.tampilkanInfo();
                ketemu = true;
            }
        }
        if (!ketemu) {
            throw new DataTidakDitemukanException("Tidak ada film genre " + genre
                    + " dengan durasi maksimal " + durasiMaks + " menit.");
        }
        cetakGaris();
    }

    /** Mendaftarkan member dengan ID unik.
     * @param member member yang didaftarkan
     * @throws DataTidakValidException jika member null atau ID sudah digunakan
     */
    public void tambahMember(Member member) throws DataTidakValidException {
        if (member == null) {
            throw new DataTidakValidException("Member tidak boleh null.");
        }
        if (dataMember.containsKey(member.getId())) {
            throw new DataTidakValidException("ID member " + member.getId() + " sudah terdaftar.");
        }
        dataMember.put(member.getId(), member);
    }

    public Member getMember(String id) throws DataTidakDitemukanException {
        Member member = dataMember.get(id.trim().toUpperCase());
        if (member == null) {
            throw new DataTidakDitemukanException("Member dengan ID " + id.trim().toUpperCase() + " tidak terdaftar.");
        }
        return member;
    }

    public void cariMember(String id) throws DataTidakDitemukanException {
        Member member = getMember(id);
        System.out.println("\nMember ditemukan -> ID: " + member.getId()
                + " | Nama: " + member.getNama() + " | Poin: " + member.getPoin());
    }

    public void lihatSemuaMember() {
        if (dataMember.isEmpty()) {
            System.out.println("\nBelum ada member terdaftar.");
            return;
        }
        System.out.println("\n--- Daftar Member (Total: " + dataMember.size() + ") ---");
        ArrayList<String> urutanId = new ArrayList<>(dataMember.keySet());
        Collections.sort(urutanId);
        int nomor = 1;
        for (String id : urutanId) {
            Member m = dataMember.get(id);
            System.out.printf("%-3d| %-8s | %-18s | %d poin%n", nomor++, m.getId(), m.getNama(), m.getPoin());
        }
    }

    /** Menyimpan data film, member, dan statistik transaksi ke file.
     * @return true jika penyimpanan berhasil
     */
    public boolean simpanDataKeFile() {
        try {
            return simpanDataKeFile(Path.of(FILE_DATA));
        } catch (IOException e) {
            return false;
        }
    }

    /** Menyimpan data ke lokasi file yang ditentukan.
     * @param lokasi lokasi file tujuan
     * @return true jika penyimpanan berhasil
     * @throws IOException jika file tidak dapat ditulis
     */
    public boolean simpanDataKeFile(Path lokasi) throws IOException {
        try (FileOutputStream fileKeluar = new FileOutputStream(lokasi.toFile());
             ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar)) {
            mesinPembeku.writeObject(daftarFilm);
            mesinPembeku.writeObject(dataMember);
            mesinPembeku.writeInt(TransaksiTiket.getTotalTiketTerjual());
            mesinPembeku.writeDouble(TransaksiTiket.getTotalPendapatan());
            mesinPembeku.flush();
            return true;
        }
    }

    /** Memuat data tersimpan jika file tersedia.
     * @return true jika data berhasil dimuat
     */
    @SuppressWarnings("unchecked")
    public boolean muatDataDariFile() {
        try {
            return muatDataDariFile(Path.of(FILE_DATA));
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            return false;
        }
    }

    /** Memuat data dari lokasi file yang ditentukan.
     * @param lokasi lokasi file sumber
     * @return true jika data berhasil dimuat
     * @throws IOException jika file gagal dibaca
     * @throws ClassNotFoundException jika kelas objek tersimpan tidak ditemukan
     */
    public boolean muatDataDariFile(Path lokasi) throws IOException, ClassNotFoundException {
        File fileData = lokasi.toFile();
        if (!fileData.exists()) {
            return false;
        }
        try (FileInputStream fileMasuk = new FileInputStream(fileData);
             ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk)) {
            ArrayList<Film> filmDimuat = (ArrayList<Film>) mesinPembangkit.readObject();
            HashMap<String, Member> memberDimuat = (HashMap<String, Member>) mesinPembangkit.readObject();
            int tiketDimuat = mesinPembangkit.readInt();
            double pendapatanDimuat = mesinPembangkit.readDouble();
            if (filmDimuat == null || memberDimuat == null || tiketDimuat < 0 || pendapatanDimuat < 0) {
                return false;
            }
            daftarFilm = filmDimuat;
            dataMember = memberDimuat;
            TransaksiTiket.setStatistik(tiketDimuat, pendapatanDimuat);
            return true;
        }
    }

    public void bacaLogTransaksi() {
        System.out.println("\n--- Isi " + TransaksiTiket.FILE_LOG + " ---");
        System.out.println(getLogTransaksiTeks());
    }

    public String getLogTransaksiTeks() {
        File fileLog = new File(TransaksiTiket.FILE_LOG);
        if (!fileLog.exists()) {
            return "Belum ada log transaksi (" + TransaksiTiket.FILE_LOG + " belum dibuat).";
        }

        try {
            StringBuilder isi = new StringBuilder();
            int jumlahCatatan = 0;
            try (Scanner mesinBaca = new Scanner(fileLog)) {
                while (mesinBaca.hasNextLine()) {
                    isi.append(mesinBaca.nextLine()).append("\n");
                    jumlahCatatan++;
                }
            }
            isi.append("--- Total ").append(jumlahCatatan).append(" catatan ---");
            return isi.toString();
        } catch (IOException e) {
            return "[FILE] Gagal membaca log: " + e.getMessage();
        }
    }

    /** Mengembalikan daftar film yang tidak dapat dimodifikasi pemanggil.
     * @return daftar film read-only
     */
    public List<Film> getDaftarFilm() {
        return Collections.unmodifiableList(daftarFilm);
    }

    public String getDaftarMemberTeks() {
        if (dataMember.isEmpty()) {
            return "Belum ada member terdaftar.";
        }
        StringBuilder isi = new StringBuilder();
        isi.append(String.format("Daftar Member (Total: %d)%n%n", dataMember.size()));
        ArrayList<String> urutanId = new ArrayList<>(dataMember.keySet());
        Collections.sort(urutanId);
        int nomor = 1;
        for (String id : urutanId) {
            Member m = dataMember.get(id);
            isi.append(String.format("%-3d| %-8s | %-18s | %d poin%n", nomor++, m.getId(), m.getNama(), m.getPoin()));
        }
        return isi.toString();
    }

    public String getInfoBioskopTeks() {
        return nama.toUpperCase() + "\n\nKomponen internal bioskop (Composition):\n"
                + "- " + studioReguler.getInfoTeks() + "\n"
                + "- " + studioPremium.getInfoTeks() + "\n\n"
                + "Total kapasitas  : " + (studioReguler.getKapasitasKursi() + studioPremium.getKapasitasKursi()) + " kursi\n"
                + "Film tayang      : " + daftarFilm.size() + " film\n"
                + "Member terdaftar : " + dataMember.size() + " orang";
    }

    private static void cetakHeader() {
        System.out.println();
        cetakGaris();
        System.out.printf("%-3s| %-10s | %-26s | %-14s | %-8s | %-11s | %s%n",
                "No", "Jenis", "Judul", "Genre", "Durasi", "Harga Tiket", "Detail");
        cetakGaris();
    }

    private static void cetakGaris() {
        for (int i = 0; i < 112; i++) {
            System.out.print("-");
        }
        System.out.println();
    }
}
