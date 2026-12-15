package com.mycompany.sistembioskop.test;

import com.mycompany.sistembioskop.model.Bioskop;
import com.mycompany.sistembioskop.model.DataTidakValidException;
import com.mycompany.sistembioskop.model.Film;
import com.mycompany.sistembioskop.model.FilmReguler;
import com.mycompany.sistembioskop.model.Member;
import com.mycompany.sistembioskop.model.TransaksiTiket;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ModelTest {
    private ModelTest() { }

    public static void main(String[] args) throws Exception {
        testTambahFilmValid();
        testJudulFilmDuplikat();
        testFilmNullDitolak();
        testKoleksiTidakDapatDiubah();
        testMemberDuplikat();
        testPersistensiFile();
        System.out.println("6/6 Model Test PASS");
    }

    private static void testTambahFilmValid() throws Exception {
        Bioskop bioskop = bioskopBaru();
        bioskop.tambahFilm(film("Film Uji"));
        assert bioskop.getJumlahFilm() == 1 : "Film valid harus tersimpan";
    }

    private static void testJudulFilmDuplikat() throws Exception {
        Bioskop bioskop = bioskopBaru();
        bioskop.tambahFilm(film("Film Sama"));
        boolean ditolak = false;
        try { bioskop.tambahFilm(film("film sama")); }
        catch (DataTidakValidException e) { ditolak = true; }
        assert ditolak : "Judul duplikat harus ditolak";
        assert bioskop.getJumlahFilm() == 1 : "Data duplikat tidak boleh masuk";
    }

    private static void testFilmNullDitolak() throws Exception {
        Bioskop bioskop = bioskopBaru();
        boolean ditolak = false;
        try { bioskop.tambahFilm(null); }
        catch (DataTidakValidException e) { ditolak = true; }
        assert ditolak : "Film null harus ditolak";
    }

    private static void testKoleksiTidakDapatDiubah() throws Exception {
        Bioskop bioskop = bioskopBaru();
        bioskop.tambahFilm(film("Film Enkapsulasi"));
        boolean ditolak = false;
        try { bioskop.getDaftarFilm().clear(); }
        catch (UnsupportedOperationException e) { ditolak = true; }
        assert ditolak : "Getter harus mengembalikan koleksi read-only";
    }

    private static void testMemberDuplikat() throws Exception {
        Bioskop bioskop = bioskopBaru();
        bioskop.tambahMember(new Member("MBR900", "Member Uji"));
        boolean ditolak = false;
        try { bioskop.tambahMember(new Member("MBR900", "Member Lain")); }
        catch (DataTidakValidException e) { ditolak = true; }
        assert ditolak : "ID member duplikat harus ditolak";
    }

    private static void testPersistensiFile() throws Exception {
        Path folder = Files.createTempDirectory("cinetix-test-");
        Path fileData = folder.resolve(Bioskop.FILE_DATA);
        try {
            Bioskop sumber = bioskopBaru();
            sumber.tambahFilm(film("Film Persistensi"));
            sumber.tambahMember(new Member("MBR901", "Persistensi"));
            assert sumber.simpanDataKeFile(fileData) : "Penyimpanan harus berhasil";
            Bioskop tujuan = bioskopBaru();
            assert tujuan.muatDataDariFile(fileData) : "Pemuatan harus berhasil";
            assert tujuan.getJumlahFilm() == 1 : "Film harus kembali dimuat";
            assert tujuan.getJumlahMember() == 1 : "Member harus kembali dimuat";
            assert Files.exists(folder.resolve(Bioskop.FILE_DATA)) : "File data harus terbentuk";
        } finally {
            try (var files = Files.walk(folder)) {
                files.sorted(java.util.Comparator.reverseOrder()).map(Path::toFile).forEach(File::delete);
            }
        }
    }

    private static Bioskop bioskopBaru() throws DataTidakValidException {
        TransaksiTiket.setStatistik(0, 0);
        return new Bioskop("CineTix Test");
    }

    private static Film film(String judul) throws DataTidakValidException {
        return new FilmReguler(judul, "Drama", 100, 35000, 1);
    }
}
