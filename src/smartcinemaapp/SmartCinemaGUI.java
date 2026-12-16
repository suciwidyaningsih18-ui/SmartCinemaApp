package smartcinemaapp;

import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;

public class SmartCinemaGUI extends Application {

    private static final String MERAH = "-fx-border-color: red;";
    private static final String STYLE_ERROR = "-fx-text-fill: red; -fx-font-size: 11px;";

   
    private final ArrayList<Tiket> daftarTiket = new ArrayList<>();
    private final HashMap<String, String> dataAnggota = new HashMap<>();

    private Stage stage;
    private Scene sceneLogin;
    private Scene sceneDashboard;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;

        // Muat data hasil serialization (Modul 11)
        MainCinema.muatDataDariFile(daftarTiket, dataAnggota);
        if (daftarTiket.isEmpty()) {
            isiDataContoh();
        }

        buatSceneLogin();
        if (!buatSceneDashboard()) {
            Platform.exit();
            return;
        }

        // WindowEvent: konfirmasi saat jendela ditutup (tombol X)
        stage.setOnCloseRequest(this::konfirmasiTutup);

        tampilkanLogin();
        stage.show();
    }

    private void konfirmasiTutup(WindowEvent event) {
        boolean setuju = DialogHelper.konfirmasi("Keluar Aplikasi", "Tutup Smart Cinema?",
                "Data akan disimpan otomatis sebelum jendela ditutup.");
        if (setuju) {
            MainCinema.simpanDataKeFile(daftarTiket, dataAnggota);
            MainCinema.catatLog("Aplikasi GUI ditutup (data disimpan otomatis)");
        } else {
            event.consume();   // mencegah jendela tertutup
        }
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
        stage.setMinWidth(940);
        stage.setMinHeight(640);
        stage.setScene(sceneDashboard);
        stage.sizeToScene();
        stage.centerOnScreen();
        MainCinema.catatLog("Petugas login ke dashboard GUI");
    }

 
    private void buatSceneLogin() {
        Label judul = new Label("SMART CINEMA SYSTEM");
        judul.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");
        Label sub = new Label("Login Petugas");

        TextField fieldUser = new TextField();
        fieldUser.setPromptText("Username");
        Label errUser = new Label();
        errUser.setStyle(STYLE_ERROR);
        PasswordField fieldPass = new PasswordField();
        fieldPass.setPromptText("Password");
        Label errPass = new Label();
        errPass.setStyle(STYLE_ERROR);

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(4);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Username:"), 0, 0);
        form.add(fieldUser, 1, 0);
        form.add(errUser, 1, 1);
        form.add(new Label("Password:"), 0, 2);
        form.add(fieldPass, 1, 2);
        form.add(errPass, 1, 3);

        Button tombolMasuk = new Button("Masuk");
        Button tombolReset = new Button("Reset");
        HBox barisTombol = new HBox(10, tombolMasuk, tombolReset);
        barisTombol.setAlignment(Pos.CENTER);

        VBox root = new VBox(12, judul, sub, form, barisTombol);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));

        Runnable prosesLogin = () -> {
            errUser.setText("");
            errPass.setText("");
            fieldUser.setStyle("");
            fieldPass.setStyle("");
            String user = fieldUser.getText().trim();
            String pass = fieldPass.getText();
            boolean valid = true;

          
            if (user.isEmpty()) {
                errUser.setText("Username wajib diisi.");
                fieldUser.setStyle(MERAH);
                valid = false;
            }
            if (pass.isEmpty()) {
                errPass.setText("Password wajib diisi.");
                fieldPass.setStyle(MERAH);
                valid = false;
            }
            if (!valid) {
                return;
            }
            if (user.equals("admin") && pass.equals("admin123")) {
                fieldPass.clear();
                tampilkanDashboard();
            } else {
                fieldPass.clear();
                fieldPass.setStyle(MERAH);
                DialogHelper.error("Login Gagal", "Username atau password salah!");
            }
        };

       
        tombolMasuk.setOnAction(e -> prosesLogin.run());
        tombolReset.setOnAction(e -> {
            fieldUser.clear();
            fieldPass.clear();
            errUser.setText("");
            errPass.setText("");
            fieldUser.setStyle("");
            fieldPass.setStyle("");
        });
      
        fieldPass.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                prosesLogin.run();
            }
        });

        sceneLogin = new Scene(root, 400, 360);
    }

        private boolean buatSceneDashboard() {
        try {
            URL lokasi = getClass().getResource("DashboardView.fxml");
            if (lokasi == null) {
                throw new IOException("File DashboardView.fxml tidak ditemukan di package smartcinemaapp.");
            }
            FXMLLoader loader = new FXMLLoader(lokasi);
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.setData(daftarTiket, dataAnggota);
            controller.setAksiLogout(this::tampilkanLogin);
            sceneDashboard = new Scene(root, 1000, 660);
            return true;
        } catch (IOException | RuntimeException e) {
            e.printStackTrace();
            DialogHelper.error("Gagal Memuat Tampilan", "Dashboard tidak dapat dimuat:\n" + e);
            return false;
        }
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

    public static void main(String[] args) {
        launch(args);
    }
}