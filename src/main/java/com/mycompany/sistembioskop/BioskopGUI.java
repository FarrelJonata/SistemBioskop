package com.mycompany.sistembioskop;

import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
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
    private VBox panelTambah;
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

        stage.setOnCloseRequest(e -> bioskop.simpanDataKeFile());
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
        panelTambah = buatPanelTambah();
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

        HBox navbar = new HBox(15, judul, pengisi, labelPetugas, tombolLogout);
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

    private Button buatTombolNav(String teks, java.util.function.Supplier<VBox> tujuan) {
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
        tabelFilm.getColumns().add(kolomDetail);
        kolomDetail.prefWidthProperty().bind(tabelFilm.widthProperty().subtract(75 + 210 + 110 + 80 + 110 + 20));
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
                + "Detail        : " + film.getDetailTeks();
        tampilkanPesan(Alert.AlertType.INFORMATION, "Detail Film", isi);
    }

    private VBox buatPanelTambah() {
        Label judul = judulPanel("Tambah Film Baru");

        ComboBox<String> comboJenis = new ComboBox<>(FXCollections.observableArrayList("Reguler", "3D", "IMAX", "VIP"));
        comboJenis.setValue("Reguler");
        TextField fieldJudul = new TextField();
        TextField fieldGenre = new TextField();
        TextField fieldDurasi = new TextField();
        TextField fieldHarga = new TextField();
        TextField fieldEkstra1 = new TextField();
        TextField fieldEkstra2 = new TextField();
        Label labelEkstra1 = new Label();
        Label labelEkstra2 = new Label();

        Runnable aturEkstra = () -> {
            String jenis = comboJenis.getValue();
            boolean adaDua = jenis.equals("IMAX") || jenis.equals("VIP");
            switch (jenis) {
                case "Reguler":
                    labelEkstra1.setText("Nomor studio (1-10)");
                    break;
                case "3D":
                    labelEkstra1.setText("Biaya kacamata (Rp)");
                    break;
                case "IMAX":
                    labelEkstra1.setText("Biaya premium (Rp)");
                    labelEkstra2.setText("Ukuran layar");
                    break;
                default:
                    labelEkstra1.setText("Biaya layanan VIP (Rp)");
                    labelEkstra2.setText("Jenis kursi (Recliner/Sofa)");
            }
            labelEkstra2.setVisible(adaDua);
            labelEkstra2.setManaged(adaDua);
            fieldEkstra2.setVisible(adaDua);
            fieldEkstra2.setManaged(adaDua);
        };
        comboJenis.setOnAction(e -> aturEkstra.run());
        aturEkstra.run();

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(10);
        form.add(new Label("Jenis film"), 0, 0);
        form.add(comboJenis, 1, 0);
        form.add(new Label("Judul film"), 0, 1);
        form.add(fieldJudul, 1, 1);
        form.add(new Label("Genre"), 0, 2);
        form.add(fieldGenre, 1, 2);
        form.add(new Label("Durasi (menit)"), 0, 3);
        form.add(fieldDurasi, 1, 3);
        form.add(new Label("Harga dasar (Rp)"), 0, 4);
        form.add(fieldHarga, 1, 4);
        form.add(labelEkstra1, 0, 5);
        form.add(fieldEkstra1, 1, 5);
        form.add(labelEkstra2, 0, 6);
        form.add(fieldEkstra2, 1, 6);

        Button tombolSimpan = new Button("Simpan Film");
        aturHover(tombolSimpan, GAYA_TOMBOL, GAYA_TOMBOL_HOVER);
        tombolSimpan.setOnAction(e -> {
            try {
                String jenis = comboJenis.getValue();
                String judulFilm = fieldJudul.getText();
                String genre = fieldGenre.getText();
                int durasi = Integer.parseInt(fieldDurasi.getText().trim());
                double harga = Double.parseDouble(fieldHarga.getText().trim());
                String ekstra1 = fieldEkstra1.getText().trim();

                Film baru;
                switch (jenis) {
                    case "Reguler":
                        baru = new FilmReguler(judulFilm, genre, durasi, harga, Integer.parseInt(ekstra1));
                        break;
                    case "3D":
                        baru = new Film3D(judulFilm, genre, durasi, harga, Double.parseDouble(ekstra1));
                        break;
                    case "IMAX":
                        baru = new FilmIMAX(judulFilm, genre, durasi, harga,
                                Double.parseDouble(ekstra1), fieldEkstra2.getText());
                        break;
                    default:
                        baru = new FilmVIP(judulFilm, genre, durasi, harga,
                                Double.parseDouble(ekstra1), fieldEkstra2.getText());
                }
                bioskop.tambahFilm(baru);

                fieldJudul.clear();
                fieldGenre.clear();
                fieldDurasi.clear();
                fieldHarga.clear();
                fieldEkstra1.clear();
                fieldEkstra2.clear();
                perbaruiStatus("Film \"" + baru.getJudul() + "\" berhasil ditambahkan.");
                tampilkanPesan(Alert.AlertType.INFORMATION, "Berhasil", "Film \"" + baru.getJudul() + "\" berhasil ditambahkan.");
            } catch (NumberFormatException ex) {
                tampilkanPesan(Alert.AlertType.ERROR, "Input salah", "Durasi, harga, dan biaya harus berupa angka.");
            } catch (DataTidakValidException ex) {
                tampilkanPesan(Alert.AlertType.WARNING, "Data tidak valid", ex.getMessage());
            }
        });

        return buatPanel(judul, form, tombolSimpan);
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

    private void tampilkanPanel(VBox panel) {
        dashboardRoot.setCenter(panel);
        if (panel == panelFilm) {
            refreshTabel();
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
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(isi);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
