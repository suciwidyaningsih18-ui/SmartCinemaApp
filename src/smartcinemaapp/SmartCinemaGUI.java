package smartcinemaapp;

import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;
import javafx.stage.WindowEvent;
import smartcinemaapp.controller.DashboardController;
import smartcinemaapp.controller.LoginController;
import smartcinemaapp.model.Bioskop;
import smartcinemaapp.model.LogTransaksi;
import smartcinemaapp.model.TiketIMAX;
import smartcinemaapp.model.TiketReguler;
import smartcinemaapp.model.TiketVIP;
import smartcinemaapp.view.DialogHelper;

/**
 * Titik masuk aplikasi (bootstrapper MVC): membuat Model, memuat View (FXML),
 * menyuntikkan Model ke Controller, dan mengatur perpindahan Scene.
 */
public class SmartCinemaGUI extends Application {

    private static final String PATH_LOGIN_FXML = "/smartcinemaapp/view/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/smartcinemaapp/view/DashboardView.fxml";

    private static final double LEBAR_LOGIN = 400;
    private static final double TINGGI_LOGIN = 360;
    private static final double LEBAR_DASHBOARD = 1000;
    private static final double TINGGI_DASHBOARD = 660;
    private static final double LEBAR_MINIMAL_DASHBOARD = 940;
    private static final double TINGGI_MINIMAL_DASHBOARD = 640;

    private Bioskop bioskop;
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        bioskop = new Bioskop();
        muatDataAwal();
        stage.setOnCloseRequest(this::konfirmasiTutup);
        tampilkanLogin();
        stage.show();
    }

    /** Memuat data hasil serialization; jika kosong, isi data contoh. */
    private void muatDataAwal() {
        try {
            bioskop.muatDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.peringatan("Muat Data",
                    "Gagal memuat data awal dari berkas: " + e.getMessage()
                    + "\nAplikasi dimulai dengan data kosong.");
        }
        if (bioskop.getJumlahTiket() == 0) {
            isiDataContoh();
        }
    }

    private void isiDataContoh() {
        try {
            bioskop.tambahTiket(new TiketReguler("Andi", "Dune", 50000, "A1"));
            bioskop.tambahTiket(new TiketVIP("Budi", "Oppenheimer", 60000, "Popcorn"));
            bioskop.tambahTiket(new TiketIMAX("Citra", "Avatar", 70000, "IMAX"));
        } catch (Exception e) {
            DialogHelper.error("Data Contoh", "Gagal mengisi data contoh: " + e.getMessage());
        }
    }

    /** WindowEvent: konfirmasi saat jendela ditutup; consume() membatalkan penutupan. */
    private void konfirmasiTutup(WindowEvent event) {
        boolean setuju = DialogHelper.konfirmasi("Keluar Aplikasi", "Tutup Smart Cinema?",
                "Data akan disimpan otomatis sebelum jendela ditutup.");
        if (!setuju) {
            event.consume();
            return;
        }
        try {
            bioskop.simpanKeFile();
            LogTransaksi.catat("Aplikasi GUI ditutup (data disimpan otomatis)");
        } catch (IOException e) {
            boolean tetapTutup = DialogHelper.konfirmasi("Gagal Menyimpan",
                    "Data tidak dapat disimpan: " + e.getMessage(), "Tutup aplikasi tanpa menyimpan?");
            if (!tetapTutup) {
                event.consume();
            }
        }
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();
            LoginController controller = loader.getController();
            controller.setAksiLoginBerhasil(this::tampilkanDashboard);

            Scene scene = new Scene(root, LEBAR_LOGIN, TINGGI_LOGIN);
            scene.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });
            stage.setTitle("Smart Cinema - Login Petugas");
            stage.setMinWidth(0);
            stage.setMinHeight(0);
            stage.setResizable(false);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.error("Gagal Memuat Tampilan", "LoginView.fxml tidak dapat dimuat:\n" + e);
        }
    }

    private void tampilkanDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();
            DashboardController controller = loader.getController();
            controller.initData(bioskop, this::tampilkanLogin);   // Dependency Injection

            Scene scene = new Scene(root, LEBAR_DASHBOARD, TINGGI_DASHBOARD);
            scene.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpan);   // shortcut Ctrl+S
            stage.setTitle("Smart Cinema - Dashboard Utama");
            stage.setResizable(true);
            stage.setMinWidth(LEBAR_MINIMAL_DASHBOARD);
            stage.setMinHeight(TINGGI_MINIMAL_DASHBOARD);
            stage.setScene(scene);
            stage.sizeToScene();
            stage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.error("Gagal Memuat Tampilan", "DashboardView.fxml tidak dapat dimuat:\n" + e);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}