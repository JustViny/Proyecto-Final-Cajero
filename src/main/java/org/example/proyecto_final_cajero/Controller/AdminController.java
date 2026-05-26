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
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.Singleton.SesionAdmin;

import java.util.List;
import java.util.Optional;

/**
 * Controlador del panel de administración.
 *
 * <p>Permite al administrador ver, crear, editar y eliminar clientes,
 * así como modificar saldos y visualizar un resumen en un {@link BarChart}.</p>
 */
public class AdminController {

    @FXML
    private TableView<ModeloCliente> tablaClientes;
    @FXML
    private TableColumn<ModeloCliente, String> colPin;
    @FXML
    private TableColumn<ModeloCliente, String> colNombre;
    @FXML
    private TableColumn<ModeloCliente, Double> colSaldo;
    @FXML
    private BarChart<String, Number> barChart;
    @FXML
    private Label totalClientesLabel;
    @FXML
    private Label saldoTotalLabel;
    @FXML
    private Label saldoPromedioLabel;

    private ObservableList<ModeloCliente> clientes;

    /**
     * Inicializa la tabla y carga los datos al abrir la vista.
     */
    @FXML
    public void initialize() {
        colPin.setCellValueFactory(new PropertyValueFactory<>("pin"));
        colNombre.setCellValueFactory(new PropertyValueFactory<>("nombre"));
        colSaldo.setCellValueFactory(new PropertyValueFactory<>("saldo"));

        colSaldo.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : String.format("$%.2f", item));
            }
        });

        cargarDatos();
    }

    /**
     * Carga la lista de clientes desde la BD y actualiza tabla, chart y resumen.
     */
    private void cargarDatos() {
        List<ModeloCliente> lista = SesionAdmin.getInstancia().getAdminDAO().obtenerTodos();
        clientes = FXCollections.observableArrayList(lista);
        tablaClientes.setItems(clientes);
        actualizarChart();
        actualizarResumen();
    }

    /**
     * Actualiza el BarChart con el saldo de cada cliente.
     */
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

    /**
     * Actualiza los labels de resumen: total clientes, saldo total y promedio.
     */
    private void actualizarResumen() {
        int total = clientes.size();
        double saldoTotal = clientes.stream().mapToDouble(ModeloCliente::getSaldo).sum();
        double promedio = total > 0 ? saldoTotal / total : 0;
        totalClientesLabel.setText(String.valueOf(total));
        saldoTotalLabel.setText(String.format("$%.2f", saldoTotal));
        saldoPromedioLabel.setText(String.format("$%.2f", promedio));
    }

    /**
     * Abre el formulario para crear un nuevo cliente.
     */
    @FXML
    private void handleNuevoCliente() {
        abrirFormularioCliente(null);
    }

    /**
     * Abre el formulario para editar el cliente seleccionado.
     */
    @FXML
    private void handleEditarCliente() {
        ModeloCliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta("Selecciona un cliente para editar.", Alert.AlertType.WARNING);
            return;
        }
        abrirFormularioCliente(seleccionado);
    }

    /**
     * Elimina el cliente seleccionado previa confirmación.
     */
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
            boolean ok = SesionAdmin.getInstancia().getAdminDAO()
                    .eliminarCliente(seleccionado.getPin());
            mostrarAlerta(ok ? "Cliente eliminado correctamente." : "Error al eliminar el cliente.",
                    ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
            if (ok) cargarDatos();
        }
    }

    /**
     * Permite modificar el saldo del cliente seleccionado.
     */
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
        dialog.showAndWait().ifPresent(valor -> {
            try {
                double nuevoSaldo = Double.parseDouble(valor.replace(",", "."));
                if (nuevoSaldo < 0) {
                    mostrarAlerta("El saldo no puede ser negativo.", Alert.AlertType.WARNING);
                    return;
                }
                boolean ok = SesionAdmin.getInstancia().getAdminDAO()
                        .actualizarSaldo(seleccionado.getPin(), nuevoSaldo);
                mostrarAlerta(ok ? "Saldo actualizado correctamente." : "Error al actualizar el saldo.",
                        ok ? Alert.AlertType.INFORMATION : Alert.AlertType.ERROR);
                if (ok) cargarDatos();
            } catch (NumberFormatException e) {
                mostrarAlerta("Ingresa un número válido.", Alert.AlertType.ERROR);
            }
        });
    }

    /**
     * Recarga los datos de la tabla.
     */
    @FXML
    private void handleRefrescar() {
        cargarDatos();
    }

    /**
     * Cierra la sesión del administrador y regresa al login.
     */
    @FXML
    private void handleSalir() {
        SesionAdmin.getInstancia().cerrarSesion();
        try {
            Stage stage = (Stage) tablaClientes.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/login-view.fxml",
                    "Cajero Automático", 800, 600);
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Abre el formulario de cliente en una ventana modal.
     *
     * @param clienteEditar cliente a editar, o {@code null} para crear uno nuevo
     */
    private void abrirFormularioCliente(ModeloCliente clienteEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/org/example/proyecto_final_cajero/admin-cliente-view.fxml"));
            Stage modal = new Stage();
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.initOwner(tablaClientes.getScene().getWindow());
            modal.setTitle(clienteEditar == null ? "Nuevo Cliente" : "Editar Cliente");
            modal.setScene(new Scene(loader.load(), 420, 340));
            modal.setResizable(false);
            AdminClienteController ctrl = loader.getController();
            ctrl.setCliente(clienteEditar);
            ctrl.setOnGuardado(() -> cargarDatos());
            modal.showAndWait();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Muestra una alerta con el mensaje y tipo especificados.
     *
     * @param mensaje texto a mostrar
     * @param tipo    tipo de alerta
     */
    private void mostrarAlerta(String mensaje, Alert.AlertType tipo) {
        new Alert(tipo, mensaje, ButtonType.OK).showAndWait();
    }
}