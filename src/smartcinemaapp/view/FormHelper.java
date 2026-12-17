package smartcinemaapp.view;

import javafx.scene.control.Control;
import javafx.scene.control.Label;


public final class FormHelper {

    public static final String STYLE_ERROR = "-fx-border-color: red;";

    
    @FunctionalInterface
    public interface Aturan {
        void periksa();
    }

    private FormHelper() {
    }

    public static void tandai(Control kontrol, Label label, String pesan) {
        label.setText(pesan);
        kontrol.setStyle(STYLE_ERROR);
    }

    public static void bersihkan(Control kontrol, Label label) {
        label.setText("");
        kontrol.setStyle("");
    }

    public static boolean periksa(Control kontrol, Label label, Aturan aturan) {
        try {
            aturan.periksa();
            return true;
        } catch (IllegalArgumentException e) {
            tandai(kontrol, label, e.getMessage());
            return false;
        }
    }
}