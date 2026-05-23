package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.MainApp;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.ModeloTransaccion;
import org.example.proyecto_final_cajero.Model.SesionUsuario;
import org.example.proyecto_final_cajero.Model.Strategy.*;

import java.util.List;

public class TransaccionController {

    @FXML private Label tituloLabel;
    @FXML private Label resultadoLabel;
    @FXML private TextField montoField;
    @FXML private Button ejecutarBtn;
    @FXML private PieChart pieChart;
    @FXML private Label chartTituloLabel;

    private String tipo;

    public void setTipo(String tipo) {
        this.tipo = tipo;
        configurarVista();
        cargarChart();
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

    private void cargarChart() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        List<ModeloTransaccion> historial = sesion.getTransaccionDAO()
                .obtenerPorPin(sesion.getClienteActual().getPin());

        double totalRetiros = historial.stream()
                .filter(t -> "RETIRO".equals(t.getTipo()))
                .mapToDouble(ModeloTransaccion::getMonto).sum();

        double totalDepositos = historial.stream()
                .filter(t -> "DEPOSITO".equals(t.getTipo()))
                .mapToDouble(ModeloTransaccion::getMonto).sum();

        long consultas = historial.stream()
                .filter(t -> "CONSULTA".equals(t.getTipo())).count();

        pieChart.getData().clear();

        if (totalRetiros > 0)
            pieChart.getData().add(new PieChart.Data("Retiros $" + String.format("%.0f", totalRetiros), totalRetiros));
        if (totalDepositos > 0)
            pieChart.getData().add(new PieChart.Data("Depósitos $" + String.format("%.0f", totalDepositos), totalDepositos));
        if (consultas > 0)
            pieChart.getData().add(new PieChart.Data("Consultas (" + consultas + ")", consultas));

        if (pieChart.getData().isEmpty()) {
            pieChart.getData().add(new PieChart.Data("Sin movimientos", 1));
        }

        chartTituloLabel.setText("Mis movimientos (" + historial.size() + " total)");
    }

    @FXML
    private void handleEjecutar() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        ModeloCliente cliente = sesion.getClienteActual();

        try {
            switch (tipo) {
                case "SALDO" -> {
                    StrategyConsultarSaldo s = new StrategyConsultarSaldo(sesion.getTransaccionDAO());
                    s.ejecutar(cliente);
                    resultadoLabel.setText(s.getResultado());
                }
                case "RETIRO" -> {
                    double monto = Double.parseDouble(montoField.getText());
                    StrategyRetiro s = new StrategyRetiro(monto, sesion.getClienteDAO(), sesion.getTransaccionDAO());
                    s.ejecutar(cliente);
                    resultadoLabel.setText(s.getResultado());
                }
                case "DEPOSITO" -> {
                    double monto = Double.parseDouble(montoField.getText());
                    StrategyDepositar s = new StrategyDepositar(monto, sesion.getClienteDAO(), sesion.getTransaccionDAO());
                    s.ejecutar(cliente);
                    resultadoLabel.setText(s.getResultado());
                }
            }
            cargarChart(); // Refrescar chart tras operación
        } catch (NumberFormatException e) {
            resultadoLabel.setText("Ingresa un monto válido.");
        }
    }

    @FXML
    private void handleRegresar() {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("menu-view.fxml"));
            Stage stage = (Stage) tituloLabel.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 800, 600));
            stage.setTitle("Cajero - Menú Principal");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}