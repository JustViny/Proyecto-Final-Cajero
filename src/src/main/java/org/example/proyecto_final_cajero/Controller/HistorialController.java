package org.example.proyecto_final_cajero.Controller;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.ModeloTransaccion;
import org.example.proyecto_final_cajero.Model.Singleton.SesionUsuario;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador del historial de transacciones del cliente activo.
 *
 * <p>Muestra en una {@link TableView} todos los movimientos del cliente
 * ordenados por fecha descendente. Usa {@link Map} para agrupar y calcular
 * el resumen por tipo de operación.</p>
 */
public class HistorialController {

    @FXML
    private TableView<ModeloTransaccion> tablaHistorial;
    @FXML
    private TableColumn<ModeloTransaccion, String> colFecha;
    @FXML
    private TableColumn<ModeloTransaccion, String> colTipo;
    @FXML
    private TableColumn<ModeloTransaccion, String> colMonto;
    @FXML
    private Label clienteLabel;
    @FXML
    private Label resumenLabel;

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Inicializa la tabla y carga el historial del cliente activo.
     * Llamado automáticamente por JavaFX al cargar el FXML.
     */
    @FXML
    public void initialize() {
        configurarColumnas();
        cargarHistorial();
    }

    /**
     * Configura las columnas de la tabla con sus respectivos valores.
     * Usa {@code PropertyValueFactory} para enlazar con los getters del modelo.
     */
    private void configurarColumnas() {
        colFecha.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getFecha().format(FORMATO_FECHA)));

        colTipo.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        formatearTipo(cell.getValue().getTipo())));

        colMonto.setCellValueFactory(cell ->
                new javafx.beans.property.SimpleStringProperty(
                        cell.getValue().getMonto() == 0
                                ? "-"
                                : String.format("$%.2f", cell.getValue().getMonto())));
    }

    /**
     * Carga el historial desde la base de datos y actualiza la tabla y el resumen.
     * Usa un {@link Map} para agrupar los montos por tipo de operación.
     */
    private void cargarHistorial() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        String pin = sesion.getClienteActual().getPin();
        String nombre = sesion.getClienteActual().getNombre();

        clienteLabel.setText("Cliente: " + nombre);

        List<ModeloTransaccion> historial =
                sesion.getTransaccionDAO().obtenerPorPin(pin);

        tablaHistorial.setItems(FXCollections.observableArrayList(historial));

        // Map: tipo → suma de montos — uso de colecciones requerido por el proyecto
        Map<String, Double> totalesPorTipo = historial.stream()
                .filter(t -> t.getMonto() > 0)
                .collect(Collectors.groupingBy(
                        t -> formatearTipo(t.getTipo()),
                        Collectors.summingDouble(ModeloTransaccion::getMonto)));

        StringBuilder resumen = new StringBuilder("Resumen: ");
        totalesPorTipo.forEach((tipo, total) ->
                resumen.append(tipo)
                        .append(": $").append(String.format("%.2f", total))
                        .append("  "));

        resumenLabel.setText(historial.isEmpty()
                ? "Sin movimientos registrados."
                : resumen.toString());
    }

    /**
     * Convierte el tipo interno de transacción a un texto legible para el usuario.
     *
     * @param tipo tipo interno almacenado en BD
     * @return texto legible en español
     */
    private String formatearTipo(String tipo) {
        return switch (tipo) {
            case "RETIRO" -> "Retiro";
            case "DEPOSITO" -> "Depósito";
            case "CONSULTA" -> "Consulta";
            case "TRANSFERENCIA_SAL" -> "Transferencia enviada";
            case "TRANSFERENCIA_ENT" -> "Transferencia recibida";
            default -> tipo;
        };
    }

    /**
     * Regresa al menú principal del cajero.
     */
    @FXML
    private void handleRegresar() {
        try {
            Stage stage = (Stage) tablaHistorial.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/menu-view.fxml",
                    "Cajero - Menú Principal", 800, 600);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}