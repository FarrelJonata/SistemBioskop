
package com.mycompany.sistembioskop.controller;

import com.mycompany.sistembioskop.model.*;
import com.mycompany.sistembioskop.view.DialogHelper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Optional;
import java.util.function.Consumer;

import javafx.beans.value.ObservableValue;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.event.ActionEvent;
import javafx.util.StringConverter;

/** Controller untuk formulir pengelolaan film. */
public class FormFilmController {

    private static final int BATAS_SINOPSIS = 200;
    private static final String GAYA_ERROR = "-fx-border-color: #dc2626;";
    private static final String POLA_JUDUL = "^[\\p{L}0-9 .,:!?'\\-]{2,60}$";

    @FXML private ToggleGroup tgJenis;
    @FXML private RadioButton rbReguler;
    @FXML private TextField tfJudul;
    @FXML private ComboBox<String> cbGenre;
    @FXML private TextField tfDurasi;
    @FXML private TextField tfHarga;
    @FXML private Label lblEkstra1;
    @FXML private TextField tfEkstra1;
    @FXML private Label lblEkstra2;
    @FXML private TextField tfEkstra2;
    @FXML private DatePicker dpRilis;
    @FXML private TextArea taSinopsis;
    @FXML private Label lblSinopsis;
    @FXML private CheckBox chkTayang;
    @FXML private Label lblErrJudul;
    @FXML private Label lblErrGenre;
    @FXML private Label lblErrDurasi;
    @FXML private Label lblErrHarga;
    @FXML private Label lblErrEkstra1;
    @FXML private Label lblErrEkstra2;
    @FXML private Label lblErrRilis;
    @FXML private ListView<Film> lvFilm;

    private Bioskop bioskop;
    private Consumer<String> pelaporStatus = pesan -> { };

    @FXML
    public void initialize() {

        cbGenre.getItems().addAll(
                "Drama", "Komedi", "Aksi", "Animasi",
                "Romantis", "Fiksi Ilmiah", "Horor", "Dokumenter"
        );

        for (Label label : new Label[]{
            lblErrJudul, lblErrGenre, lblErrDurasi,
            lblErrHarga, lblErrEkstra1, lblErrEkstra2,
            lblErrRilis
        }) {
            label.managedProperty().bind(label.textProperty().isNotEmpty());
            label.visibleProperty().bind(label.textProperty().isNotEmpty());
        }

        lvFilm.setCellFactory(daftar -> new ListCell<Film>() {
            @Override
            protected void updateItem(Film film, boolean kosong) {
                super.updateItem(film, kosong);

                if (kosong || film == null) {
                    setText(null);
                } else {
                    setText(film.getJudul() + " [" + film.getJenis() + "]"
                            + (film.isSedangTayang() ? "" : " - tidak tayang"));
                }
            }
        });

        dpRilis.setConverter(new StringConverter<LocalDate>() {

            private final DateTimeFormatter format =
                    DateTimeFormatter.ofPattern("dd-MM-yyyy");

            @Override
            public String toString(LocalDate tanggal) {
                return tanggal == null ? "" : format.format(tanggal);
            }

            @Override
            public LocalDate fromString(String teks) {
                if (teks == null || teks.trim().isEmpty()) {
                    return null;
                }

                try {
                    return LocalDate.parse(teks.trim(), format);
                } catch (DateTimeParseException e) {
                    return null;
                }
            }
        });

        pantauPerubahan(tfJudul, lblErrJudul, tfJudul.textProperty());
        pantauPerubahan(cbGenre, lblErrGenre, cbGenre.valueProperty());
        pantauPerubahan(tfDurasi, lblErrDurasi, tfDurasi.textProperty());
        pantauPerubahan(tfHarga, lblErrHarga, tfHarga.textProperty());
        pantauPerubahan(tfEkstra1, lblErrEkstra1, tfEkstra1.textProperty());
        pantauPerubahan(tfEkstra2, lblErrEkstra2, tfEkstra2.textProperty());
        pantauPerubahan(dpRilis, lblErrRilis, dpRilis.valueProperty());

        taSinopsis.textProperty().addListener(
                (pengamat, lama, baru) -> taSinopsis.setStyle("")
        );

        aturFieldEkstra("Reguler");
    }

    private void pantauPerubahan(
            Control kolom,
            Label label,
            ObservableValue<?> nilai) {

        nilai.addListener((pengamat, lama, baru) -> {
            label.setText("");
            kolom.setStyle("");
        });
    }

    /**
     * Menyuntikkan Model bioskop ke controller.
     *
     * @param bioskop model yang digunakan controller
     */
    public void setBioskop(Bioskop bioskop) {
        this.bioskop = bioskop;
        segarkanDaftar();
    }

    /**
     * Mengatur callback untuk pembaruan status aplikasi.
     *
     * @param pelaporStatus callback penerima pesan status
     */
    public void setPelaporStatus(Consumer<String> pelaporStatus) {
        this.pelaporStatus = pelaporStatus;
    }

    /** Memperbarui daftar film pada komponen View. */
    public void segarkanDaftar() {
        if (bioskop != null) {
            lvFilm.getItems().setAll(bioskop.getDaftarFilm());
        }
    }

    @FXML
    private void handleJenisBerubah(ActionEvent event) {
        RadioButton sumber = (RadioButton) event.getSource();
        aturFieldEkstra(sumber.getText());
    }

    @FXML
    private void handleOperasi(ActionEvent event) {
        Button sumberTombol = (Button) event.getSource();

        if (sumberTombol.getId().equals("btnSimpan")) {
            simpan();
        } else if (sumberTombol.getId().equals("btnReset")) {
            resetForm();
            pelaporStatus.accept("Form tambah film direset.");
        }
    }

    @FXML
    private void handleEnter(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            simpan();
        }
    }

    @FXML
    private void handleShortcut(KeyEvent event) {
        if (event.isControlDown() && event.getCode() == KeyCode.S) {
            simpan();
            event.consume();
        }
    }

    @FXML
    private void handleKetikSinopsis(KeyEvent event) {
        TextArea sumber = (TextArea) event.getSource();
        int panjang = sumber.getText().length();

        lblSinopsis.setText(panjang + "/" + BATAS_SINOPSIS + " karakter");

        lblSinopsis.setStyle(
                panjang > BATAS_SINOPSIS
                ? "-fx-text-fill: #dc2626;"
                : "-fx-text-fill: #6b7280;"
        );
    }

    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        if (event.getButton() == MouseButton.PRIMARY
                && event.getClickCount() == 2) {
            ubahJudul();
        }
    }

    @FXML
    private void handleUbahStatus(ActionEvent event) {
        Film dipilih = lvFilm.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            DialogHelper.peringatan(
                    "Tidak Ada Pilihan",
                    "Pilih film pada daftar terlebih dahulu."
            );
            return;
        }

        String statusSaatIni = dipilih.isSedangTayang()
                ? "Sedang tayang"
                : "Tidak tayang";

        Optional<String> hasil = DialogHelper.pilih(
                "Ubah Status Tayang",
                "Status untuk \"" + dipilih.getJudul() + "\"",
                "Pilih status:",
                statusSaatIni,
                Arrays.asList("Sedang tayang", "Tidak tayang")
        );

        hasil.ifPresent(pilihan -> {
            dipilih.setSedangTayang(pilihan.equals("Sedang tayang"));
            segarkanDaftar();

            pelaporStatus.accept(
                    "Status \"" + dipilih.getJudul()
                    + "\" diubah menjadi " + pilihan + "."
            );

            DialogHelper.informasi(
                    "Status Diperbarui",
                    "\"" + dipilih.getJudul()
                    + "\" kini berstatus: " + pilihan + "."
            );
        });
    }

    @FXML
    private void handleHapus(ActionEvent event) {
        Film dipilih = lvFilm.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            DialogHelper.peringatan(
                    "Tidak Ada Pilihan",
                    "Pilih film pada daftar terlebih dahulu."
            );
            return;
        }

        boolean setuju = DialogHelper.konfirmasi(
                "Konfirmasi Penghapusan",
                "Hapus Data Film",
                "Apakah Anda yakin ingin menghapus film \""
                + dipilih.getJudul() + "\"?"
        );

        if (setuju) {
            bioskop.hapusFilm(dipilih);
            segarkanDaftar();

            pelaporStatus.accept(
                    "Film \"" + dipilih.getJudul() + "\" dihapus."
            );

            DialogHelper.informasi(
                    "Terhapus",
                    "Data film telah dihapus."
            );
        } else {
            pelaporStatus.accept("Penghapusan dibatalkan.");
        }
    }

    private void ubahJudul() {
        Film dipilih = lvFilm.getSelectionModel().getSelectedItem();

        if (dipilih == null) {
            return;
        }

        Optional<String> hasil = DialogHelper.inputTeks(
                "Ubah Judul Film",
                "Pembaruan judul film",
                "Judul baru:",
                dipilih.getJudul()
        );

        hasil.ifPresent(judulBaru -> {
            try {
                String bersih = judulBaru.trim();

                if (!bersih.matches(POLA_JUDUL)) {
                    throw new DataTidakValidException(
                            "Judul 2-60 karakter, hanya huruf, angka, dan tanda baca umum."
                    );
                }

                if (!bersih.equalsIgnoreCase(dipilih.getJudul())
                        && bioskop.adaFilmDenganJudul(bersih)) {
                    throw new DataTidakValidException(
                            "Judul \"" + bersih + "\" sudah terdaftar."
                    );
                }

                dipilih.setJudul(bersih);
                segarkanDaftar();

                pelaporStatus.accept(
                        "Judul film diperbarui menjadi \"" + bersih + "\"."
                );

                DialogHelper.informasi(
                        "Berhasil",
                        "Judul film berhasil diperbarui."
                );

            } catch (DataTidakValidException e) {
                DialogHelper.error("Judul Tidak Valid", e.getMessage());
            }
        });
    }

    private void simpan() {
        bersihkanError();

        try {
            if (!validasiForm()) {
                DialogHelper.peringatan(
                        "Validasi Gagal",
                        "Periksa kembali isian yang ditandai merah."
                );
                return;
            }

            Film baru = buatFilm();
            lengkapiDataFilm(baru);
            simpanFilmBaru(baru);

        } catch (NumberFormatException e) {
            DialogHelper.error(
                    "Kesalahan Input",
                    "Durasi, harga, dan biaya harus berupa angka yang valid."
            );

        } catch (DataTidakValidException e) {
            DialogHelper.error("Data Tidak Valid", e.getMessage());

        } catch (NullPointerException e) {
            DialogHelper.error(
                    "Kesalahan Sistem",
                    "Form belum terhubung ke data bioskop."
            );

        } catch (RuntimeException e) {
            DialogHelper.error(
                    "Kesalahan Tak Terduga",
                    "Terjadi kesalahan sistem. Silakan coba lagi."
            );
        }
    }

    private void lengkapiDataFilm(Film film)
            throws DataTidakValidException {

        film.setTanggalRilis(dpRilis.getValue());
        film.setSinopsis(taSinopsis.getText());
        film.setSedangTayang(chkTayang.isSelected());
    }

    /**
     * Menambahkan film baru ke Model dan memperbarui tampilan.
     *
     * @param film film yang akan disimpan
     * @throws DataTidakValidException jika data film tidak valid
     */
    private void simpanFilmBaru(Film film)
            throws DataTidakValidException {

        bioskop.tambahFilm(film);
        segarkanDaftar();
        resetForm();

        pelaporStatus.accept(
                "Film \"" + film.getJudul()
                + "\" berhasil disimpan lewat form FXML."
        );

        DialogHelper.informasi(
                "Berhasil",
                "Film \"" + film.getJudul() + "\" berhasil disimpan."
        );
    }

    private Film buatFilm() throws DataTidakValidException {
        String jenis = jenisTerpilih();
        String judul = tfJudul.getText();
        String genre = cbGenre.getValue();

        int durasi = Integer.parseInt(tfDurasi.getText().trim());
        double harga = Double.parseDouble(tfHarga.getText().trim());
        String ekstra1 = tfEkstra1.getText().trim();

        switch (jenis) {
            case "Reguler":
                return new FilmReguler(
                        judul, genre, durasi, harga,
                        Integer.parseInt(ekstra1)
                );

            case "3D":
                return new Film3D(
                        judul, genre, durasi, harga,
                        Double.parseDouble(ekstra1)
                );

            case "IMAX":
                return new FilmIMAX(
                        judul, genre, durasi, harga,
                        Double.parseDouble(ekstra1),
                        tfEkstra2.getText()
                );

            default:
                return new FilmVIP(
                        judul, genre, durasi, harga,
                        Double.parseDouble(ekstra1),
                        tfEkstra2.getText()
                );
        }
    }

    private boolean validasiForm() {
        boolean valid = true;
        String jenis = jenisTerpilih();
        String judul = tfJudul.getText().trim();

        if (judul.isEmpty()) {
            tandaiError(
                    tfJudul, lblErrJudul,
                    "Judul film wajib diisi."
            );
            valid = false;

        } else if (!judul.matches(POLA_JUDUL)) {
            tandaiError(
                    tfJudul, lblErrJudul,
                    "Judul 2-60 karakter, hanya huruf, angka, dan tanda baca umum."
            );
            valid = false;

        } else if (bioskop.adaFilmDenganJudul(judul)) {
            tandaiError(
                    tfJudul, lblErrJudul,
                    "Judul \"" + judul + "\" sudah terdaftar."
            );
            valid = false;
        }

        if (cbGenre.getValue() == null) {
            tandaiError(
                    cbGenre, lblErrGenre,
                    "Genre wajib dipilih."
            );
            valid = false;
        }

        try {
            int durasi = Integer.parseInt(tfDurasi.getText().trim());

            if (durasi < 1 || durasi > 600) {
                tandaiError(
                        tfDurasi, lblErrDurasi,
                        "Durasi harus antara 1 - 600 menit."
                );
                valid = false;
            }

        } catch (NumberFormatException e) {
            tandaiError(
                    tfDurasi, lblErrDurasi,
                    "Durasi wajib berupa angka bulat."
            );
            valid = false;
        }

        try {
            double harga = Double.parseDouble(tfHarga.getText().trim());

            if (harga <= 0 || harga > 500000) {
                tandaiError(
                        tfHarga, lblErrHarga,
                        "Harga harus lebih dari 0 dan maksimal Rp 500.000."
                );
                valid = false;
            }

        } catch (NumberFormatException e) {
            tandaiError(
                    tfHarga, lblErrHarga,
                    "Harga wajib berupa angka."
            );
            valid = false;
        }

        try {
            if (jenis.equals("Reguler")) {
                int studio = Integer.parseInt(tfEkstra1.getText().trim());

                if (studio < 1 || studio > 10) {
                    tandaiError(
                            tfEkstra1, lblErrEkstra1,
                            "Nomor studio harus antara 1 - 10."
                    );
                    valid = false;
                }

            } else {
                double biaya = Double.parseDouble(tfEkstra1.getText().trim());

                if (biaya < 0) {
                    tandaiError(
                            tfEkstra1, lblErrEkstra1,
                            "Biaya tidak boleh negatif."
                    );
                    valid = false;
                }
            }

        } catch (NumberFormatException e) {
            tandaiError(
                    tfEkstra1, lblErrEkstra1,
                    "Isian ini wajib berupa angka."
            );
            valid = false;
        }

        if ((jenis.equals("IMAX") || jenis.equals("VIP"))
                && tfEkstra2.getText().trim().isEmpty()) {

            tandaiError(
                    tfEkstra2, lblErrEkstra2,
                    "Isian ini wajib diisi."
            );
            valid = false;
        }

        LocalDate rilis = dpRilis.getValue();
        String teksRilis = dpRilis.getEditor().getText().trim();

        if (rilis == null && !teksRilis.isEmpty()) {
            rilis = dpRilis.getConverter().fromString(teksRilis);

            if (rilis != null) {
                dpRilis.setValue(rilis);
            }
        }

        if (rilis == null) {
            String pesanRilis = teksRilis.isEmpty()
                    ? "Tanggal rilis wajib dipilih."
                    : "Format tanggal harus dd-MM-yyyy (contoh: 20-12-2026).";

            tandaiError(dpRilis, lblErrRilis, pesanRilis);
            valid = false;

        } else if (rilis.isBefore(LocalDate.of(1900, 1, 1))) {
            tandaiError(
                    dpRilis, lblErrRilis,
                    "Tanggal rilis tidak boleh sebelum tahun 1900."
            );
            valid = false;
        }

        if (taSinopsis.getText().trim().length() > BATAS_SINOPSIS) {
            taSinopsis.setStyle(GAYA_ERROR);

            lblSinopsis.setText(
                    taSinopsis.getText().trim().length()
                    + "/200 karakter - melebihi batas"
            );

            lblSinopsis.setStyle("-fx-text-fill: #dc2626;");
            valid = false;
        }

        return valid;
    }

    private void tandaiError(
            Control kolom,
            Label label,
            String pesan) {

        label.setText(pesan);
        kolom.setStyle(GAYA_ERROR);
    }

    private void bersihkanError() {
        Label[] daftarLabel = {
            lblErrJudul, lblErrGenre, lblErrDurasi,
            lblErrHarga, lblErrEkstra1, lblErrEkstra2,
            lblErrRilis
        };

        for (Label label : daftarLabel) {
            label.setText("");
        }

        Control[] daftarKolom = {
            tfJudul, cbGenre, tfDurasi, tfHarga,
            tfEkstra1, tfEkstra2, dpRilis, taSinopsis
        };

        for (Control kolom : daftarKolom) {
            kolom.setStyle("");
        }
    }

    private void resetForm() {
        bersihkanError();

        tfJudul.clear();
        cbGenre.setValue(null);
        tfDurasi.clear();
        tfHarga.clear();
        tfEkstra1.clear();
        tfEkstra2.clear();

        dpRilis.setValue(null);
        taSinopsis.clear();

        lblSinopsis.setText("0/200 karakter");
        lblSinopsis.setStyle("-fx-text-fill: #6b7280;");

        chkTayang.setSelected(true);
        rbReguler.setSelected(true);

        aturFieldEkstra("Reguler");
    }

    private String jenisTerpilih() {
        RadioButton terpilih =
                (RadioButton) tgJenis.getSelectedToggle();

        return terpilih.getText();
    }

    private void aturFieldEkstra(String jenis) {
        boolean adaDua = jenis.equals("IMAX") || jenis.equals("VIP");

        switch (jenis) {
            case "Reguler":
                lblEkstra1.setText("Nomor studio (1-10)");
                break;

            case "3D":
                lblEkstra1.setText("Biaya kacamata (Rp)");
                break;

            case "IMAX":
                lblEkstra1.setText("Biaya premium (Rp)");
                lblEkstra2.setText("Ukuran layar");
                break;

            default:
                lblEkstra1.setText("Biaya layanan VIP (Rp)");
                lblEkstra2.setText("Jenis kursi (Recliner/Sofa)");
        }

        lblEkstra2.setVisible(adaDua);
        lblEkstra2.setManaged(adaDua);

        tfEkstra2.setVisible(adaDua);
        tfEkstra2.setManaged(adaDua);

        tfEkstra1.clear();
        tfEkstra2.clear();

        tfEkstra1.setStyle("");
        tfEkstra2.setStyle("");

        lblErrEkstra1.setText("");
        lblErrEkstra2.setText("");
    }
}
