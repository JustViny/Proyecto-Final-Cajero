package org.example.proyecto_final_cajero.Controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.MainApp;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.SesionAdmin;

import java.util.List;
import java.util.Optional;

public class AdminController {

    // ── Tabla ──
    @FXML private TableView<ModeloCliente> tablaClientes;
    @FXML private TableColumn<ModeloCliente, String> colPin;
    @FXML private TableColumn<ModeloCliente, String> colNombre;
    @FXML private TableColumn<ModeloCliente, Double> colSaldo;

    // ── Chart ──
    @FXML private BarChart<String, Number> barChart;

    // ── Labels de resumen ──
    @FXML private Label totalClientesLabel;
    @FXML private Label saldoTotalLabel;
    @FXML private Label saldoPromedioLabel;

    private ObservableList<ModeloCliente> clientes;

    @FXML
    public void initialize() {
        colPin.setCellValueFactory(new PropertyValueFactory<>("pin"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colSaldo.setCellValueFactory(new PropertyValueFactory<>("saldo"));

        // Formatear columna saldo
        colSaldo.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("$%.2f", item));
            }
        });

        cargarDatos();
    }

    private void cargarDatos() {
        List<ModeloCliente> lista = SesionAdmin.getInstancia().getAdminDAO().obtenerTodosClientes();
        clientes = FXCollections.observableArrayList(lista);
        tablaClientes.setItems(clientes);
        actualizarChart();
        actualizarResumen();
    }

    private void actualizarChart() {
        barChart.getData().clear();
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        serie.setName("Saldo");
        for (ModeloCliente c : clientes) {
            serie.getData().add(new XYChart.Data<>(c.getNombre(), c.getSaldo()));
        }
        barChart.getData().add(serie);
        barChart.setLegendVisible(false);
    }

    private void actualizarResumen() {
        int total = clientes.size();
        double saldoTotal = clientes.stream().mapToDouble(ModeloCliente::getSaldo).sum();
        double promedio = total > 0 ? saldoTotal / total : 0;

        totalClientesLabel.setText(String.valueOf(total));
        saldoTotalLabel.setText(String.format("$%.2f", saldoTotal));
        saldoPromedioLabel.setText(String.format("$%.2f", promedio));
    }

    @FXML
    private void handleNuevoCliente() {
        abrirFormularioCliente(null);
    }

    @FXML
    private void handleEditarCliente() {
        ModeloCliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un cliente para editar.", Alert.AlertType.WARNING);
            return;
        }
        abrirFormularioCliente(seleccionado);
    }

    @FXML
    private void handleEliminarCliente() {
        ModeloCliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un cliente para eliminar.", Alert.AlertType.WARNING);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("¿Eliminar a " + seleccionado.getNombre() + "?");
        confirm.setContentText("Esta acción también eliminará todas sus transacciones.");
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean ok = SesionAdmin.getInstancia().getAdminDAO().eliminarCliente(seleccionado.getPin());
            if (ok) {
                mostrarAlerta("Cliente eliminado correctamente.", Alert.AlertType.INFORMATION);
                cargarDatos();
            } else {
                mostrarAlerta("Error al eliminar el cliente.", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleModificarSaldo() {
        ModeloCliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un cliente para modificar su saldo.", Alert.AlertType.WARNING);
            return;
        }

        TextInputDialog dialog = new TextInputDialog(String.format("%.2f", seleccionado.getSaldo()));
        dialog.setTitle("Modificar Saldo");
        dialog.setHeaderText("Cliente: " + seleccionado.getNombre());
        dialog.setContentText("Nuevo saldo:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(valor -> {
            try {
                double nuevoSaldo = Double.parseDouble(valor.replace(",", "."));
                if (nuevoSaldo < 0) {
                    mostrarAlerta("El saldo no puede ser negativo.", Alert.AlertType.WARNING);
                    return;
                }
                boolean ok = SesionAdmin.getInstancia().getAdminDAO().actualizarSaldo(seleccionado.getPin(), nuevoSaldo);
                if (ok) {
                    mostrarAlerta("Saldo actualizado correctamente.", Alert.AlertType.INFORMATION);
                    cargarDatos();
                } else {
                    mostrarAlerta("Error al actualizar el saldo.", Alert.AlertType.ERROR);
                }
            } catch (NumberFormatException e) {
                mostrarAlerta("Ingresa un número válido.", Alert.AlertType.ERROR);
            }
        });
    }

    @FXML
    private void handleRefrescar() {
        cargarDatos();
    }

    @FXML
    private void handleSalir() {
        SesionAdmin.getInstancia().cerrarSesion();
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("login-view.fxml"));
            Stage stage = (Stage) tablaClientes.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 800, 600));
            stage.setTitle("Cajero Automático");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void abrirFormularioCliente(ModeloCliente clienteEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("admin-cliente-view.fxml"));
            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaClientes.getScene().getWindow());
            modal.setTitle(clienteEditar == null ? "Nuevo Cliente" : "Editar Cliente");
            modal.setScene(new Scene(loader.load(), 420, 340));
            modal.setResizable(false);

            AdminClienteController ctrl = loader.getController();
            ctrl.setCliente(clienteEditar);
            ctrl.setOnGuardado      (() -> cargarDatos());

            modal.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void mostrarAlerta(String mensaje, Alert.AlertType tipo) {
        Alert alert = new Alert(tipo, mensaje, ButtonType.OK);
        alert.showAndWait();
    }
}