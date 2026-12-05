package com.mycompany.sistembioskop;

import java.io.IOException;
import java.util.Optional;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import javafx.util.StringConverter;

public class BioskopGUI extends Application {
    private static final String USERNAME_VALID = "admin";
    private static final String PASSWORD_VALID = "admin123";

    private static final String GAYA_TOMBOL = "-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;";
    private static final String GAYA_TOMBOL_HOVER = "-fx-background-color: #1d4ed8; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;";
    private static final String GAYA_NAV = "-fx-background-color: transparent; -fx-text-fill: #111827; -fx-alignment: center-left; -fx-cursor: hand;";
    private static final String GAYA_NAV_HOVER = "-fx-background-color: #dbeafe; -fx-text-fill: #1d4ed8; -fx-alignment: center-left; -fx-cursor: hand;";

    private Stage stage;
    private Bioskop bioskop;
    private Scene sceneLogin;
    private Scene sceneDashboard;
    private BorderPane dashboardRoot;

    private final Label labelPetugas = new Label();
    private final Label labelStatus = new Label();
    private final Label labelStatistik = new Label();

    private VBox panelFilm;
    private Node panelTambah;
    private FormFilmController formFilmController;
    private VBox panelTransaksi;
    private VBox panelMember;
    private VBox panelData;

    private TextField fieldCari;
    private ComboBox<String> comboFilter;
    private TableView<Film> tabelFilm;
    private ComboBox<Film> comboPilihFilm;
    private TextArea areaMember;
    private TextArea areaData;

    @Override
    public void start(Stage primaryStage) {
        this.stage = primaryStage;
        siapkanData();

        sceneLogin = buatSceneLogin();
        sceneDashboard = buatSceneDashboard();

        stage.setOnCloseRequest(this::tanganiPenutupanJendela);
        tampilkanLogin();
        stage.show();
    }

    private void siapkanData() {
        try {
            bioskop = new Bioskop("CineTix Lampung");
            if (!bioskop.muatDataDariFile()) {
                SistemBioskop.isiDataAwal(bioskop);
            }
        } catch (DataTidakValidException e) {
            throw new IllegalStateException("Gagal menyiapkan data bioskop: " + e.getMessage());
        }
    }

    private void tampilkanLogin() {
        stage.setScene(sceneLogin);
        stage.setTitle("CineTix Lampung - Login Petugas");
        stage.setResizable(false);
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        stage.setScene(sceneDashboard);
        stage.setTitle("CineTix Lampung - Dashboard Petugas");
        stage.setResizable(true);
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setWidth(1100);
        stage.setHeight(660);
        stage.centerOnScreen();
        tampilkanPanel(panelFilm);
    }

    private Scene buatSceneLogin() {
        Label judul = new Label("CineTix Lampung");
        judul.setStyle("-fx-font-size: 28px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        Label subjudul = new Label("Sistem Manajemen Bioskop - Login Petugas");
        subjudul.setStyle("-fx-text-fill: #6b7280;");

        TextField fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        PasswordField fieldPass = new PasswordField();
        fieldPass.setPromptText("Password");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(new Label("Password"), 0, 1);
        form.add(fieldPass, 1, 1);

        Label labelPesan = new Label("Gunakan username admin dan password admin123");
        labelPesan.setStyle("-fx-text-fill: #6b7280;");

        Button tombolMasuk = new Button("Masuk");
        tombolMasuk.setPrefWidth(160);
        aturHover(tombolMasuk, GAYA_TOMBOL, GAYA_TOMBOL_HOVER);

        Runnable prosesLogin = () -> {
            if (fieldUser.getText().trim().equals(USERNAME_VALID) && fieldPass.getText().equals(PASSWORD_VALID)) {
                labelPetugas.setText("Petugas: " + fieldUser.getText().trim());
                fieldPass.clear();
                labelPesan.setText("Gunakan username admin dan password admin123");
                labelPesan.setStyle("-fx-text-fill: #6b7280;");
                tampilkanDashboard();
            } else {
                labelPesan.setText("Username atau password salah!");
                labelPesan.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            }
        };
        tombolMasuk.setOnAction(e -> prosesLogin.run());
        fieldPass.setOnAction(e -> prosesLogin.run());

        VBox root = new VBox(18, judul, subjudul, form, tombolMasuk, labelPesan);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(30));
        root.setStyle("-fx-background-color: #f3f4f6;");
        return new Scene(root, 480, 420);
    }

    private Scene buatSceneDashboard() {
        dashboardRoot = new BorderPane();

        panelFilm = buatPanelFilm();
        panelTambah = buatPanelTambahFXML();
        panelTransaksi = buatPanelTransaksi();
        panelMember = buatPanelMember();
        panelData = buatPanelData();

        dashboardRoot.setTop(buatNavbar());
        dashboardRoot.setLeft(buatSidebar());
        dashboardRoot.setBottom(buatStatusBar());
        dashboardRoot.setCenter(panelFilm);

        Scene scene = new Scene(dashboardRoot, 1100, 660);
        scene.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
                comboFilter.setValue("Semua");
                tampilkanPanel(panelFilm);
                perbaruiStatus("Pencarian direset dengan shortcut ESC.");
            }
        });
        return scene;
    }

    private HBox buatNavbar() {
        Label judul = new Label("CineTix Lampung");
        judul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        labelPetugas.setStyle("-fx-text-fill: #e5e7eb;");

        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);

        Button tombolLogout = new Button("Logout");
        aturHover(tombolLogout, "-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;",
                "-fx-background-color: #dc2626; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        tombolLogout.setOnAction(e -> tampilkanLogin());

        Button tombolKeluar = new Button("Keluar");
        aturHover(tombolKeluar, "-fx-background-color: #4b5563; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;",
                "-fx-background-color: #374151; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand;");
        tombolKeluar.setOnAction(e -> stage.fireEvent(new WindowEvent(stage, WindowEvent.WINDOW_CLOSE_REQUEST)));

        HBox navbar = new HBox(15, judul, pengisi, labelPetugas, tombolLogout, tombolKeluar);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(12, 20, 12, 20));
        navbar.setStyle("-fx-background-color: #1f2937;");
        return navbar;
    }

    private VBox buatSidebar() {
        Label menu = new Label("MENU");
        menu.setStyle("-fx-font-weight: bold; -fx-text-fill: #6b7280;");

        VBox sidebar = new VBox(6, menu,
                buatTombolNav("Daftar Film", () -> panelFilm),
                buatTombolNav("Tambah Film", () -> panelTambah),
                buatTombolNav("Transaksi Tiket", () -> panelTransaksi),
                buatTombolNav("Member", () -> panelMember),
                buatTombolNav("Data dan Log", () -> panelData));
        sidebar.setPadding(new Insets(15));
        sidebar.setPrefWidth(190);
        sidebar.setStyle("-fx-background-color: #f3f4f6;");
        return sidebar;
    }

    private Button buatTombolNav(String teks, java.util.function.Supplier<Node> tujuan) {
        Button tombol = new Button(teks);
        tombol.setMaxWidth(Double.MAX_VALUE);
        aturHover(tombol, GAYA_NAV, GAYA_NAV_HOVER);
        tombol.setOnAction(e -> tampilkanPanel(tujuan.get()));
        return tombol;
    }

    private HBox buatStatusBar() {
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        HBox bar = new HBox(10, labelStatus, pengisi, labelStatistik);
        bar.setPadding(new Insets(8, 20, 8, 20));
        bar.setStyle("-fx-background-color: #e5e7eb;");
        perbaruiStatus("Selamat datang di Sistem Manajemen Bioskop.");
        return bar;
    }

    private VBox buatPanelFilm() {
        Label judul = judulPanel("Daftar Film");

        fieldCari = new TextField();
        fieldCari.setPromptText("Ketik judul film...");
        fieldCari.setPrefWidth(250);
        fieldCari.setOnKeyReleased(e -> {
            if (e.getCode() != KeyCode.ESCAPE) {
                refreshTabel();
            }
        });

        comboFilter = new ComboBox<>(FXCollections.observableArrayList("Semua", "Reguler", "3D", "IMAX", "VIP"));
        comboFilter.setValue("Semua");
        comboFilter.setOnAction(e -> refreshTabel());

        HBox barCari = new HBox(10, new Label("Cari judul:"), fieldCari, new Label("Jenis:"), comboFilter);
        barCari.setAlignment(Pos.CENTER_LEFT);

        tabelFilm = new TableView<>();
        TableColumn<Film, String> kolomDetail = buatKolom("Detail", Film::getDetailTeks, 280);
        tabelFilm.getColumns().add(buatKolom("Jenis", Film::getJenis, 75));
        tabelFilm.getColumns().add(buatKolom("Judul", Film::getJudul, 210));
        tabelFilm.getColumns().add(buatKolom("Genre", Film::getGenre, 110));
        tabelFilm.getColumns().add(buatKolom("Durasi", f -> f.getDurasiMenit() + " mnt", 80));
        tabelFilm.getColumns().add(buatKolom("Harga Tiket", f -> Film.formatRupiah(f.hitungHargaTiket()), 110));
        tabelFilm.getColumns().add(buatKolom("Status", f -> f.isSedangTayang() ? "Tayang" : "Tidak tayang", 90));
        tabelFilm.getColumns().add(kolomDetail);
        kolomDetail.prefWidthProperty().bind(tabelFilm.widthProperty().subtract(75 + 210 + 110 + 80 + 110 + 90 + 20));
        tabelFilm.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                Film dipilih = tabelFilm.getSelectionModel().getSelectedItem();
                if (dipilih != null) {
                    tampilkanDetailFilm(dipilih);
                }
            }
        });
        VBox.setVgrow(tabelFilm, Priority.ALWAYS);

        Label petunjuk = new Label("Klik dua kali pada baris film untuk melihat detail. Tekan ESC untuk mereset pencarian.");
        petunjuk.setStyle("-fx-text-fill: #6b7280;");

        return buatPanel(judul, barCari, tabelFilm, petunjuk);
    }

    private TableColumn<Film, String> buatKolom(String judul, Function<Film, String> isi, double lebar) {
        TableColumn<Film, String> kolom = new TableColumn<>(judul);
        kolom.setCellValueFactory(data -> new SimpleStringProperty(isi.apply(data.getValue())));
        kolom.setPrefWidth(lebar);
        return kolom;
    }

    private void refreshTabel() {
        String kata = fieldCari.getText().trim().toLowerCase();
        String jenis = comboFilter.getValue();
        ObservableList<Film> hasil = FXCollections.observableArrayList();
        for (Film film : bioskop.getDaftarFilm()) {
            boolean cocokJudul = film.getJudul().toLowerCase().contains(kata);
            boolean cocokJenis = jenis == null || jenis.equals("Semua") || film.getJenis().equals(jenis);
            if (cocokJudul && cocokJenis) {
                hasil.add(film);
            }
        }
        tabelFilm.setItems(hasil);
        perbaruiStatus("Menampilkan " + hasil.size() + " dari " + bioskop.getJumlahFilm() + " film.");
    }

    private void tampilkanDetailFilm(Film film) {
        String isi = "Judul         : " + film.getJudul() + "\n"
                + "Jenis         : " + film.getJenis() + " (" + film.getClass().getSimpleName() + ")\n"
                + "Genre / Durasi: " + film.getGenre() + " / " + film.getDurasiMenit() + " menit\n"
                + "Harga tiket   : " + Film.formatRupiah(film.hitungHargaTiket()) + "\n"
                + "Fasilitas     : " + film.getFasilitas() + "\n"
                + "Detail        : " + film.getDetailTeks() + "\n"
                + "Tanggal rilis : " + film.getTanggalRilisTeks() + "\n"
                + "Status        : " + (film.isSedangTayang() ? "Sedang tayang" : "Tidak tayang") + "\n"
                + "Sinopsis      : " + (film.getSinopsis().isEmpty() ? "-" : film.getSinopsis());
        tampilkanPesan(Alert.AlertType.INFORMATION, "Detail Film", isi);
    }

    private Node buatPanelTambahFXML() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FormFilmView.fxml"));
            Parent akar = loader.load();
            formFilmController = loader.getController();
            formFilmController.setBioskop(bioskop);
            formFilmController.setPelaporStatus(this::perbaruiStatus);
            return akar;
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            Label labelGagal = new Label("Gagal memuat FormFilmView.fxml: " + e.getMessage());
            labelGagal.setStyle("-fx-text-fill: #dc2626; -fx-font-weight: bold;");
            return buatPanel(judulPanel("Tambah Film Baru"), labelGagal);
        }
    }

    private void tanganiPenutupanJendela(WindowEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle("Konfirmasi Keluar");
        alert.setHeaderText("Tutup aplikasi CineTix?");
        alert.setContentText("Simpan perubahan data sebelum keluar?");

        ButtonType simpanKeluar = new ButtonType("Simpan dan Keluar");
        ButtonType keluarSaja = new ButtonType("Keluar Tanpa Simpan");
        ButtonType batal = new ButtonType("Batal", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(simpanKeluar, keluarSaja, batal);

        Optional<ButtonType> hasil = alert.showAndWait();
        if (hasil.isPresent() && hasil.get() == simpanKeluar) {
            bioskop.simpanDataKeFile();
        } else if (hasil.isPresent() && hasil.get() == keluarSaja) {
            System.out.println("[FILE] Keluar tanpa menyimpan data.");
        } else {
            event.consume();
        }
    }

    private VBox buatPanelTransaksi() {
        Label judul = judulPanel("Transaksi Tiket Member");

        TextField fieldIdMember = new TextField();
        fieldIdMember.setPromptText("Contoh: MBR001");

        comboPilihFilm = new ComboBox<>();
        comboPilihFilm.setPrefWidth(380);
        comboPilihFilm.setConverter(new StringConverter<Film>() {
            @Override
            public String toString(Film film) {
                if (film == null) {
                    return "";
                }
                return film.getJudul() + " [" + film.getJenis() + "] - " + Film.formatRupiah(film.hitungHargaTiket());
            }

            @Override
            public Film fromString(String teks) {
                return null;
            }
        });

        TextField fieldJumlah = new TextField();
        fieldJumlah.setPromptText("1 - 10");
        TextField fieldPromo = new TextField();
        fieldPromo.setPromptText("Opsional, contoh: HEMAT10");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.add(new Label("ID member"), 0, 0);
        form.add(fieldIdMember, 1, 0);
        form.add(new Label("Pilih film"), 0, 1);
        form.add(comboPilihFilm, 1, 1);
        form.add(new Label("Jumlah tiket"), 0, 2);
        form.add(fieldJumlah, 1, 2);
        form.add(new Label("Kode promo"), 0, 3);
        form.add(fieldPromo, 1, 3);

        TextArea areaStruk = new TextArea();
        areaStruk.setEditable(false);
        areaStruk.setStyle("-fx-font-family: monospace;");
        areaStruk.setPromptText("Struk pembelian akan tampil di sini...");
        VBox.setVgrow(areaStruk, Priority.ALWAYS);

        Button tombolBeli = new Button("Proses Transaksi");
        aturHover(tombolBeli, GAYA_TOMBOL, GAYA_TOMBOL_HOVER);
        tombolBeli.setOnAction(e -> {
            try {
                Member pembeli = bioskop.getMember(fieldIdMember.getText());
                Film film = comboPilihFilm.getValue();
                if (film == null) {
                    throw new DataTidakValidException("Pilih film terlebih dahulu.");
                }
                int banyak = Integer.parseInt(fieldJumlah.getText().trim());
                if (banyak < 1 || banyak > 10) {
                    throw new DataTidakValidException("Jumlah tiket harus antara 1 - 10.");
                }
                areaStruk.setText(TransaksiTiket.prosesBeliTeks(pembeli, film, banyak, fieldPromo.getText()));
                perbaruiStatus("Transaksi " + pembeli.getNama() + " berhasil dicatat ke " + TransaksiTiket.FILE_LOG + ".");
            } catch (NumberFormatException ex) {
                tampilkanPesan(Alert.AlertType.ERROR, "Input salah", "Jumlah tiket harus berupa angka.");
            } catch (DataTidakValidException ex) {
                tampilkanPesan(Alert.AlertType.WARNING, "Data tidak valid", ex.getMessage());
            } catch (DataTidakDitemukanException ex) {
                tampilkanPesan(Alert.AlertType.ERROR, "Data tidak ditemukan", ex.getMessage());
            }
        });

        return buatPanel(judul, form, tombolBeli, areaStruk);
    }

    private void muatPilihanFilm() {
        comboPilihFilm.setItems(FXCollections.observableArrayList(bioskop.getDaftarFilm()));
        comboPilihFilm.getSelectionModel().selectFirst();
    }

    private VBox buatPanelMember() {
        Label judul = judulPanel("Kelola Member");

        TextField fieldId = new TextField();
        fieldId.setPromptText("ID member (MBR004)");
        TextField fieldNama = new TextField();
        fieldNama.setPromptText("Nama member");

        Button tombolTambah = new Button("Tambah Member");
        aturHover(tombolTambah, GAYA_TOMBOL, GAYA_TOMBOL_HOVER);
        Button tombolCari = new Button("Cari ID");
        aturHover(tombolCari, GAYA_TOMBOL, GAYA_TOMBOL_HOVER);

        areaMember = new TextArea();
        areaMember.setEditable(false);
        areaMember.setStyle("-fx-font-family: monospace;");
        VBox.setVgrow(areaMember, Priority.ALWAYS);

        tombolTambah.setOnAction(e -> {
            try {
                if (!fieldId.getText().trim().toUpperCase().matches("MBR\\d{3}")) {
                    throw new DataTidakValidException("Format ID member harus MBR diikuti 3 angka (contoh: MBR004).");
                }
                Member baru = new Member(fieldId.getText(), fieldNama.getText());
                bioskop.tambahMember(baru);
                fieldId.clear();
                fieldNama.clear();
                areaMember.setText(bioskop.getDaftarMemberTeks());
                perbaruiStatus("Member " + baru.getId() + " (" + baru.getNama() + ") berhasil ditambahkan.");
            } catch (DataTidakValidException ex) {
                tampilkanPesan(Alert.AlertType.WARNING, "Data tidak valid", ex.getMessage());
            }
        });

        tombolCari.setOnAction(e -> {
            try {
                Member ketemu = bioskop.getMember(fieldId.getText());
                tampilkanPesan(Alert.AlertType.INFORMATION, "Member ditemukan",
                        "ID   : " + ketemu.getId() + "\nNama : " + ketemu.getNama() + "\nPoin : " + ketemu.getPoin());
                perbaruiStatus("Member " + ketemu.getId() + " ditemukan.");
            } catch (DataTidakDitemukanException ex) {
                tampilkanPesan(Alert.AlertType.ERROR, "Data tidak ditemukan", ex.getMessage());
            }
        });

        HBox barForm = new HBox(10, fieldId, fieldNama, tombolTambah, tombolCari);
        barForm.setAlignment(Pos.CENTER_LEFT);

        return buatPanel(judul, barForm, areaMember);
    }

    private VBox buatPanelData() {
        Label judul = judulPanel("Data, File, dan Log");

        Button tombolSimpan = new Button("Simpan Data");
        Button tombolMuat = new Button("Muat Data");
        Button tombolLog = new Button("Lihat Log Transaksi");
        Button tombolInfo = new Button("Info Bioskop dan Studio");
        for (Button tombol : new Button[]{tombolSimpan, tombolMuat, tombolLog, tombolInfo}) {
            aturHover(tombol, GAYA_TOMBOL, GAYA_TOMBOL_HOVER);
        }

        areaData = new TextArea();
        areaData.setEditable(false);
        areaData.setStyle("-fx-font-family: monospace;");
        VBox.setVgrow(areaData, Priority.ALWAYS);

        tombolSimpan.setOnAction(e -> {
            boolean berhasil = bioskop.simpanDataKeFile();
            String pesan = berhasil ? "Data berhasil disimpan ke " + Bioskop.FILE_DATA
                    : "Gagal menyimpan data ke " + Bioskop.FILE_DATA;
            areaData.setText(pesan);
            perbaruiStatus(pesan);
        });
        tombolMuat.setOnAction(e -> {
            boolean berhasil = bioskop.muatDataDariFile();
            String pesan = berhasil ? "Data berhasil dimuat dari " + Bioskop.FILE_DATA
                    : "Tidak ada data yang dimuat dari " + Bioskop.FILE_DATA;
            areaData.setText(pesan);
            perbaruiStatus(pesan);
        });
        tombolLog.setOnAction(e -> {
            areaData.setText(bioskop.getLogTransaksiTeks());
            perbaruiStatus("Menampilkan isi " + TransaksiTiket.FILE_LOG + ".");
        });
        tombolInfo.setOnAction(e -> {
            areaData.setText(bioskop.getInfoBioskopTeks());
            perbaruiStatus("Menampilkan info bioskop dan studio.");
        });

        HBox barTombol = new HBox(10, tombolSimpan, tombolMuat, tombolLog, tombolInfo);
        barTombol.setAlignment(Pos.CENTER_LEFT);

        return buatPanel(judul, barTombol, areaData);
    }

    private void tampilkanPanel(Node panel) {
        dashboardRoot.setCenter(panel);
        if (panel == panelFilm) {
            refreshTabel();
        } else if (panel == panelTambah) {
            if (formFilmController != null) {
                formFilmController.segarkanDaftar();
            }
        } else if (panel == panelTransaksi) {
            muatPilihanFilm();
        } else if (panel == panelMember) {
            areaMember.setText(bioskop.getDaftarMemberTeks());
        } else if (panel == panelData) {
            areaData.setText(bioskop.getInfoBioskopTeks());
        }
        perbaruiStatus(labelStatus.getText());
    }

    private VBox buatPanel(Node... isi) {
        VBox panel = new VBox(14, isi);
        panel.setPadding(new Insets(20));
        return panel;
    }

    private Label judulPanel(String teks) {
        Label label = new Label(teks);
        label.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #111827;");
        return label;
    }

    private void aturHover(Button tombol, String gayaNormal, String gayaHover) {
        tombol.setStyle(gayaNormal);
        tombol.setOnMouseEntered(e -> tombol.setStyle(gayaHover));
        tombol.setOnMouseExited(e -> tombol.setStyle(gayaNormal));
    }

    private void perbaruiStatus(String pesan) {
        labelStatus.setText(pesan);
        labelStatistik.setText("Film: " + bioskop.getJumlahFilm()
                + " | Member: " + bioskop.getJumlahMember()
                + " | Tiket: " + TransaksiTiket.getTotalTiketTerjual()
                + " | Pendapatan: " + Film.formatRupiah(TransaksiTiket.getTotalPendapatan()));
    }

    private void tampilkanPesan(Alert.AlertType tipe, String judul, String isi) {
        DialogHelper.tampilkan(tipe, judul, isi);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
