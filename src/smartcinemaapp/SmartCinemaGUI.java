package smartcinemaapp;

import java.util.ArrayList;
import java.util.HashMap;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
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

public class SmartCinemaGUI extends Application {

    // Data modul 11
    private final ArrayList<Tiket> daftarTiket = new ArrayList<>();
    private final HashMap<String, String> dataAnggota = new HashMap<>();

    private Stage stage;
    private Scene sceneLogin, sceneDashboard;
    private TextArea areaTiket;
    private TextField fieldCari;
    private Label labelStatus;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;

        //(Modul 11)
        MainCinema.muatDataDariFile(daftarTiket, dataAnggota);
        if (daftarTiket.isEmpty()) {
            isiDataContoh();
        }

        buatSceneLogin();
        buatSceneDashboard();

        stage.setOnCloseRequest(e -> {
            MainCinema.simpanDataKeFile(daftarTiket, dataAnggota);
            MainCinema.catatLog("Aplikasi GUI ditutup (data disimpan otomatis)");
        });

        tampilkanLogin();
        stage.show();
    }

    private void tampilkanLogin() {
        stage.setTitle("Smart Cinema - Login Petugas");
        stage.setMinWidth(0);
        stage.setMinHeight(0);
        stage.setResizable(false);
        stage.setScene(sceneLogin);
        stage.sizeToScene();
        stage.centerOnScreen();
    }

    private void tampilkanDashboard() {
        stage.setTitle("Smart Cinema - Dashboard Utama");
        stage.setResizable(true);
        stage.setMinWidth(760);
        stage.setMinHeight(520);
        stage.setScene(sceneDashboard);
        stage.sizeToScene();
        stage.centerOnScreen();
        tampilkanTiket("");
        MainCinema.catatLog("Petugas login ke dashboard GUI");
    }

    private void buatSceneLogin() {
        Label judul = new Label("SMART CINEMA SYSTEM");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label sub = new Label("Login Petugas");

        TextField fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        PasswordField fieldPass = new PasswordField();
        fieldPass.setPromptText("Password");
        Label labelPesan = new Label();
        labelPesan.setStyle("-fx-text-fill: red;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(new Label("Password:"), 0, 1);
        form.add(fieldPass, 1, 1);

        Button tombolMasuk = new Button("Masuk");
        Button tombolReset = new Button("Reset");
        pasangHover(tombolMasuk);
        pasangHover(tombolReset);

        HBox barisTombol = new HBox(10, tombolMasuk, tombolReset);
        barisTombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(15, judul, sub, form, barisTombol, labelPesan);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        Runnable prosesLogin = () -> {
            if (fieldUser.getText().equals("admin") && fieldPass.getText().equals("admin123")) {
                labelPesan.setText("");
                fieldPass.clear();
                tampilkanDashboard();
            } else {
                labelPesan.setText("Username atau password salah!");
            }
        };
        tombolMasuk.setOnAction(e -> prosesLogin.run());
        fieldPass.setOnAction(e -> prosesLogin.run());
        tombolReset.setOnAction(e -> {
            fieldUser.clear();
            fieldPass.clear();
            labelPesan.setText("");
        });

        sceneLogin = new Scene(root, 400, 330);
    }

    private void buatSceneDashboard() {

        Label judul = new Label("SMART CINEMA");
        judul.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: white;");
        Label labelUser = new Label("Petugas: admin");
        labelUser.setStyle("-fx-text-fill: white;");
        Region pengisi = new Region();
        HBox.setHgrow(pengisi, Priority.ALWAYS);
        Button tombolLogout = new Button("Logout");
        HBox navbar = new HBox(10, judul, pengisi, labelUser, tombolLogout);
        navbar.setAlignment(Pos.CENTER_LEFT);
        navbar.setPadding(new Insets(10));
        navbar.setStyle("-fx-background-color: #1f3a5f;");

        // --- LEFT: VBox sebagai sidebar ---
        Button tombolSemua = new Button("Semua Tiket");
        Button tombolSimpan = new Button("Simpan Data");
        Button tombolMuat = new Button("Muat Data");
        VBox sidebar = new VBox(10, tombolSemua, tombolSimpan, tombolMuat);
        sidebar.setPadding(new Insets(12));
        sidebar.setPrefWidth(140);
        sidebar.setStyle("-fx-background-color: #eef1f6;");
        for (Button b : new Button[]{tombolSemua, tombolSimpan, tombolMuat}) {
            b.setMaxWidth(Double.MAX_VALUE);
        }

        ComboBox<String> comboJenis = new ComboBox<>();
        comboJenis.getItems().addAll("Reguler", "VIP", "IMAX");
        comboJenis.setValue("Reguler");
        TextField fieldNama = new TextField();
        fieldNama.setPromptText("Nama pemesan");
        TextField fieldFilm = new TextField();
        fieldFilm.setPromptText("Judul film");
        TextField fieldHarga = new TextField();
        fieldHarga.setPromptText("Harga dasar (angka)");
        TextField fieldDetail = new TextField();
        fieldDetail.setPromptText("Nomor kursi");
        Button tombolTambah = new Button("Tambah Tiket");

        GridPane form = new GridPane();
        form.setHgap(8);
        form.setVgap(8);
        form.add(new Label("Jenis:"), 0, 0);
        form.add(comboJenis, 1, 0);
        form.add(new Label("Nama:"), 2, 0);
        form.add(fieldNama, 3, 0);
        form.add(new Label("Film:"), 0, 1);
        form.add(fieldFilm, 1, 1);
        form.add(new Label("Harga:"), 2, 1);
        form.add(fieldHarga, 3, 1);
        form.add(new Label("Detail:"), 0, 2);
        form.add(fieldDetail, 1, 2);
        form.add(tombolTambah, 3, 2);

        fieldCari = new TextField();
        fieldCari.setPromptText("Ketik nama atau film untuk mencari...");
        HBox.setHgrow(fieldCari, Priority.ALWAYS);
        HBox barCari = new HBox(8, new Label("Cari:"), fieldCari);
        barCari.setAlignment(Pos.CENTER_LEFT);

        areaTiket = new TextArea();
        areaTiket.setEditable(false);
        VBox.setVgrow(areaTiket, Priority.ALWAYS);

        VBox center = new VBox(10, form, barCari, areaTiket);
        center.setPadding(new Insets(12));

        // --- BOTTOM: HBox sebagai status bar ---
        labelStatus = new Label("Siap.");
        HBox statusBar = new HBox(labelStatus);
        statusBar.setPadding(new Insets(6, 12, 6, 12));
        statusBar.setStyle("-fx-background-color: #dfe5ee;");

        // --- BorderPane: kerangka utama (Top, Left, Center, Bottom) ---
        BorderPane root = new BorderPane();
        root.setTop(navbar);
        root.setLeft(sidebar);
        root.setCenter(center);
        root.setBottom(statusBar);

        sceneDashboard = new Scene(root, 900, 600);

        comboJenis.setOnAction(e -> {
            String jenis = comboJenis.getValue();
            if (jenis.equals("VIP")) {
                fieldDetail.setPromptText("Paket snack");
            } else if (jenis.equals("IMAX")) {
                fieldDetail.setPromptText("Tipe studio");
            } else {
                fieldDetail.setPromptText("Nomor kursi");
            }
        });

        tombolTambah.setOnAction(e -> {
            boolean ok = tambahTiket(comboJenis.getValue(), fieldNama.getText(), fieldFilm.getText(),
                    fieldHarga.getText(), fieldDetail.getText());
            if (ok) {
                fieldNama.clear();
                fieldFilm.clear();
                fieldHarga.clear();
                fieldDetail.clear();
            }
        });
        tombolSemua.setOnAction(e -> {
            fieldCari.clear();
            tampilkanTiket("");
        });
        tombolSimpan.setOnAction(e -> {
            MainCinema.simpanDataKeFile(daftarTiket, dataAnggota);
            MainCinema.catatLog("Data disimpan dari GUI");
            setStatus("Data berhasil disimpan ke data_cinema.dat");
        });
        tombolMuat.setOnAction(e -> {
            MainCinema.muatDataDariFile(daftarTiket, dataAnggota);
            MainCinema.catatLog("Data dimuat dari GUI");
            fieldCari.clear();
            tampilkanTiket("");
            setStatus("Data dimuat dari data_cinema.dat (" + daftarTiket.size() + " tiket)");
        });
        tombolLogout.setOnAction(e -> tampilkanLogin());

        pasangHover(tombolLogout);
        pasangHover(tombolSemua);
        pasangHover(tombolSimpan);
        pasangHover(tombolMuat);
        pasangHover(tombolTambah);

        areaTiket.setOnMouseClicked(e -> {
            if (e.getClickCount() == 2) {
                double total = 0;
                for (int i = 0; i < daftarTiket.size(); i++) {
                    total += daftarTiket.get(i).hitungTotalHarga();
                }
                setStatus(String.format("Ringkasan: %d tiket | total nilai Rp%,.0f",
                        daftarTiket.size(), total));
            }
        });

        fieldCari.setOnKeyReleased(e -> tampilkanTiket(fieldCari.getText()));

        sceneDashboard.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                fieldCari.clear();
                tampilkanTiket("");
            }
        });
    }

    private boolean tambahTiket(String jenis, String nama, String film, String hargaTeks, String detail) {
        if (nama.isBlank() || film.isBlank() || detail.isBlank()) {
            setStatus("Gagal: semua kolom harus diisi!");
            return false;
        }
        try {
            double harga = Double.parseDouble(hargaTeks.trim());
            Tiket baru;
            if (jenis.equals("VIP")) {
                baru = new TiketVIP(nama, film, harga, detail);
            } else if (jenis.equals("IMAX")) {
                baru = new TiketIMAX(nama, film, harga, detail);
            } else {
                baru = new TiketReguler(nama, film, harga, detail);
            }
            daftarTiket.add(baru);   // upcasting ke Tiket
            MainCinema.catatLog("Pesan Tiket " + jenis + " (GUI) - " + nama + " - " + film);
            fieldCari.clear();
            tampilkanTiket("");
            setStatus("Tiket " + jenis + " atas nama " + nama + " berhasil ditambahkan (total "
                    + daftarTiket.size() + ")");
            return true;
        } catch (NumberFormatException ex) {
            setStatus("Gagal: harga harus berupa angka!");
        } catch (Exception ex) {
            setStatus("Gagal: " + ex.getMessage());
        }
        return false;
    }

    private void tampilkanTiket(String kata) {
        StringBuilder sb = new StringBuilder();
        int jumlah = 0;
        for (int i = 0; i < daftarTiket.size(); i++) {
            String teks = daftarTiket.get(i).getInfoTeks();   // polimorfisme
            if (teks.toLowerCase().contains(kata.toLowerCase())) {
                jumlah++;
                sb.append(jumlah).append(". ").append(teks).append("\n");
            }
        }
        areaTiket.setText(jumlah == 0 ? "Tidak ada tiket yang cocok." : sb.toString());
        setStatus("Menampilkan " + jumlah + " dari " + daftarTiket.size() + " tiket");
    }

    private void isiDataContoh() {
        try {
            daftarTiket.add(new TiketReguler("Andi", "Dune", 50000, "A1"));
            daftarTiket.add(new TiketVIP("Budi", "Oppenheimer", 60000, "Popcorn"));
            daftarTiket.add(new TiketIMAX("Citra", "Avatar", 70000, "IMAX"));
        } catch (Exception e) {
            System.out.println("Gagal mengisi data contoh: " + e.getMessage());
        }
    }

    private void setStatus(String teks) {
        labelStatus.setText(teks);
    }

    private void pasangHover(Button b) {
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #bcd6ff;"));
        b.setOnMouseExited(e -> b.setStyle(""));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
