package org.example.proyecto_final_cajero.Controller;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.MainApp;
import org.example.proyecto_final_cajero.Model.SesionUsuario;

public class MenuController {

    @FXML private Label bienvenidaLabel;

    @FXML
    public void initialize() {
        String nombre = SesionUsuario.getInstancia().getClienteActual().getNombre();
        bienvenidaLabel.setText("Bienvenido, " + nombre);
    }

    @FXML
    private void handleConsultarSaldo() { abrirTransaccion("SALDO"); }

    @FXML
    private void handleRetiro() { abrirTransaccion("RETIRO"); }

    @FXML
    private void handleDeposito() { abrirTransaccion("DEPOSITO"); }

    @FXML
    private void handleTransfrerencia() {abrirTransaccion("TRANSFERENCIA"); }

    @FXML
    private void handleSalir() {
        SesionUsuario.getInstancia().cerrarSesion();
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("login-view.fxml")
            );
            Stage stage = (Stage) bienvenidaLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(),800,600));
            stage.setTitle("Cajero - Login");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirTransaccion(String tipo) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("transaccion-view.fxml")
            );
            Stage stage = (Stage) bienvenidaLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(),800,600));
            stage.setTitle("Cajero - " + tipo);

            TransaccionController tc = loader.getController();
            tc.setTipo(tipo);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}