package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.MainApp;
import org.example.proyecto_final_cajero.Model.SesionUsuario;

public class LoginController {

    @FXML private PasswordField pinField;
    @FXML private Label mensajeLabel;

    private int intentos = 0;
    private static final int MAX_INTENTOS = 3;

    @FXML
    private void handleLogin() {
        String pin = pinField.getText();
        SesionUsuario sesion = SesionUsuario.getInstancia();

        if (sesion.login(pin)) {
            abrirMenu();
        } else {
            intentos++;
            pinField.clear();
            if (intentos >= MAX_INTENTOS) {
                mensajeLabel.setText("Demasiados intentos. Aplicación bloqueada.");
                pinField.setDisable(true);
            } else {
                mensajeLabel.setText("PIN incorrecto. Intento " + intentos + " de " + MAX_INTENTOS);
            }
        }
    }

    private void abrirMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("menu-view.fxml")
            );
            Stage stage = (Stage) pinField.getScene().getWindow();
            stage.setScene(new Scene(loader.load(),800,600));
            stage.setTitle("Cajero - Menú Principal");
        } catch (Exception e) {
            mensajeLabel.setText("Error al cargar el menú.");
            e.printStackTrace();
        }
    }
}