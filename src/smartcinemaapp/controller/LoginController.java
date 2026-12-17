package smartcinemaapp.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import smartcinemaapp.model.Validasi;
import smartcinemaapp.view.DialogHelper;
import smartcinemaapp.view.FormHelper;


public class LoginController {

    private static final String USERNAME_VALID = "admin";
    private static final String PASSWORD_VALID = "admin123";

    @FXML private TextField tfUser;
    @FXML private Label lblErrUser;
    @FXML private PasswordField pfPass;
    @FXML private Label lblErrPass;

    private Runnable aksiLoginBerhasil;

 
    public void setAksiLoginBerhasil(Runnable aksiLoginBerhasil) {
        this.aksiLoginBerhasil = aksiLoginBerhasil;
    }

   
    @FXML
    private void handleMasuk() {
        bersihkanPesan();
        boolean valid = FormHelper.periksa(tfUser, lblErrUser,
                () -> Validasi.wajibIsi(tfUser.getText(), "Username"));
        valid &= FormHelper.periksa(pfPass, lblErrPass,
                () -> Validasi.wajibIsi(pfPass.getText(), "Password"));
        if (!valid) {
            return;
        }
        if (USERNAME_VALID.equals(tfUser.getText().trim())
                && PASSWORD_VALID.equals(pfPass.getText())) {
            pfPass.clear();
            if (aksiLoginBerhasil != null) {
                aksiLoginBerhasil.run();
            }
        } else {
            pfPass.clear();
            pfPass.setStyle(FormHelper.STYLE_ERROR);
            DialogHelper.error("Login Gagal", "Username atau password salah!");
        }
    }

   
    @FXML
    private void handleEnterPassword(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            handleMasuk();
        }
    }

    
    @FXML
    private void handleReset() {
        tfUser.clear();
        pfPass.clear();
        bersihkanPesan();
    }

   
    public void handleShortcutReset() {
        handleReset();
    }

    private void bersihkanPesan() {
        FormHelper.bersihkan(tfUser, lblErrUser);
        FormHelper.bersihkan(pfPass, lblErrPass);
    }
}