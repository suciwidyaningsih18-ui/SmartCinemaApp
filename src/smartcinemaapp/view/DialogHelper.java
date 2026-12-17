package smartcinemaapp.view;

import java.util.List;
import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.TextInputDialog;


public final class DialogHelper {

    private DialogHelper() {
    }

    private static void tampil(AlertType tipe, String judul, String pesan) {
        Alert alert = new Alert(tipe);
        alert.setTitle(judul);
        alert.setHeaderText(null);
        alert.setContentText(pesan);
        alert.showAndWait();
    }

    public static void info(String judul, String pesan) {
        tampil(AlertType.INFORMATION, judul, pesan);
    }

    public static void peringatan(String judul, String pesan) {
        tampil(AlertType.WARNING, judul, pesan);
    }

    public static void error(String judul, String pesan) {
        tampil(AlertType.ERROR, judul, pesan);
    }

    
    public static boolean konfirmasi(String judul, String header, String pesan) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.setTitle(judul);
        alert.setHeaderText(header);
        alert.setContentText(pesan);
        Optional<ButtonType> hasil = alert.showAndWait();
        return hasil.isPresent() && hasil.get() == ButtonType.OK;
    }

  
    public static Optional<String> input(String judul, String header, String label, String awal) {
        TextInputDialog dialog = new TextInputDialog(awal);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }

 
    public static <T> Optional<T> pilih(String judul, String header, String label,
                                        T awal, List<T> pilihan) {
        ChoiceDialog<T> dialog = new ChoiceDialog<>(awal, pilihan);
        dialog.setTitle(judul);
        dialog.setHeaderText(header);
        dialog.setContentText(label);
        return dialog.showAndWait();
    }
}