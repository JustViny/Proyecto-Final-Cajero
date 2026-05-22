package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.MainApp;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.SesionUsuario;
import org.example.proyecto_final_cajero.Model.Strategy.*;

public class TransaccionController {

    @FXML private Label tituloLabel;
    @FXML private Label resultadoLabel;
    @FXML private TextField montoField;
    @FXML private Button ejecutarBtn;

    private String tipo;

    public void setTipo(String tipo) {
        this.tipo = tipo;
        configurarVista();
    }

    private void configurarVista() {
        switch (tipo) {
            case "SALDO" -> {
                tituloLabel.setText("Consultar Saldo");
                montoField.setVisible(false);
                ejecutarBtn.setText("Ver Saldo");
            }
            case "RETIRO" -> {
                tituloLabel.setText("Retirar Dinero");
                montoField.setPromptText("Monto a retirar");
                ejecutarBtn.setText("Retirar");
            }
            case "DEPOSITO" -> {
                tituloLabel.setText("Depositar Dinero");
                montoField.setPromptText("Monto a depositar");
                ejecutarBtn.setText("Depositar");
            }
        }
    }

    @FXML
    private void handleEjecutar() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        ModeloCliente cliente = sesion.getClienteActual();

        try {
            switch (tipo) {
                case "SALDO" -> {
                    StrategyConsultarSaldo s = new StrategyConsultarSaldo(
                            sesion.getTransaccionDAO()
                    );
                    s.ejecutar(cliente);
                    resultadoLabel.setText(s.getResultado());
                }
                case "RETIRO" -> {
                    double monto = Double.parseDouble(montoField.getText());
                    StrategyRetiro s = new StrategyRetiro(
                            monto,
                            sesion.getClienteDAO(),
                            sesion.getTransaccionDAO()
                    );
                    s.ejecutar(cliente);
                    resultadoLabel.setText(s.getResultado());
                }
                case "DEPOSITO" -> {
                    double monto = Double.parseDouble(montoField.getText());
                    StrategyDepositar s = new StrategyDepositar(
                            monto,
                            sesion.getClienteDAO(),
                            sesion.getTransaccionDAO()
                    );
                    s.ejecutar(cliente);
                    resultadoLabel.setText(s.getResultado());
                }
            }
        } catch (NumberFormatException e) {
            resultadoLabel.setText("Ingresa un monto válido.");
        }
    }

    @FXML
    private void handleRegresar() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    MainApp.class.getResource("menu-view.fxml")
            );
            Stage stage = (Stage) tituloLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(),800,600));
            stage.setTitle("Cajero - Menú Principal");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}