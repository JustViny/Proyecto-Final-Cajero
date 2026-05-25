package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.MainApp;
import org.example.proyecto_final_cajero.Model.SesionAdmin;
import org.example.proyecto_final_cajero.Model.SesionUsuario;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;
import org.example.proyecto_final_cajero.Model.Singleton.SesionUsuario;
import org.example.proyecto_final_cajero.Model.Singleton.SesionAdmin;

public class LoginController {

    @FXML private TextField usuarioAdminField;
    @FXML private PasswordField pinField;
    @FXML private Label mensajeLabel;

    private int intentos = 0;
    private static final int MAX_INTENTOS = 3;

    /**
     * Encripta el Pin del usuario
     */
    @FXML
    private void handleLogin() {

        /**
         * Encripta el PIN del usuario
         */
        String pinLimpio = pinField.getText();
        String pinEncriptado = SeguridadUtil.getInstancia().encriptarSHA(pinLimpio);
        String usuarioAdmin = usuarioAdminField.getText().trim();

        // ── Acceso admin: requiere usuario + password ──
        if (!usuarioAdmin.isEmpty()) {
            if (SesionAdmin.getInstancia().login(usuarioAdmin, pinLimpio)) {
                abrirAdmin();
            } else {
                pinField.clear();
                mensajeLabel.setText("Credenciales de administrador incorrectas.");
            }
            return;
        }

        // ── Acceso usuario normal: solo PIN ──
        SesionUsuario sesion = SesionUsuario.getInstancia();
        if (sesion.login(pinEncriptado)) {
            abrirMenu();
        } else {
            intentos++;
            pinField.clear();
            if (intentos >= MAX_INTENTOS) {
                mensajeLabel.setText("Demasiados intentos, la Aplicación a sido bloqueada.");
                pinField.setDisable(true);
            } else {
                mensajeLabel.setText("PIN incorrecto. Intento " + intentos + " de " + MAX_INTENTOS);
            }
        }
    }

    private void abrirMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("login-view.fxml"));
            Stage stage = (Stage) pinField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 800, 600));
            stage.setTitle("Cajero - Menú Principal");
        } catch (Exception e) {
            mensajeLabel.setText("Error al cargar el menú.");
            e.printStackTrace();
        }
    }

    private void abrirAdmin() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("admin-view.fxml"));
            Stage stage = (Stage) pinField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 1000, 680));
            stage.setTitle("Cajero - Panel de Administración");
        } catch (Exception e) {
            mensajeLabel.setText("Error al cargar el panel admin.");
            e.printStackTrace();
        }
    }
}