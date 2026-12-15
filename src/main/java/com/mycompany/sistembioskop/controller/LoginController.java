package com.mycompany.sistembioskop.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Controller yang memvalidasi kredensial petugas dan meneruskan hasil login. */
public class LoginController {
    private static final String USERNAME_VALID = "admin";
    private static final String PASSWORD_VALID = "admin123";
    @FXML private TextField fieldUsername;
    @FXML private PasswordField fieldPassword;
    @FXML private Label labelPesan;
    private Consumer<String> onLoginSuccess = username -> { };

    /** Menetapkan aksi setelah login berhasil.
     * @param callback aksi yang menerima username petugas
     */
    public void setOnLoginSuccess(Consumer<String> callback) {
        onLoginSuccess = callback == null ? username -> { } : callback;
    }

    @FXML private void handleLogin() {
        String username = fieldUsername.getText() == null ? "" : fieldUsername.getText().trim();
        String password = fieldPassword.getText() == null ? "" : fieldPassword.getText();
        if (USERNAME_VALID.equals(username) && PASSWORD_VALID.equals(password)) {
            labelPesan.setText("");
            fieldPassword.clear();
            onLoginSuccess.accept(username);
        } else {
            labelPesan.setText("Username atau password salah.");
        }
    }
}
