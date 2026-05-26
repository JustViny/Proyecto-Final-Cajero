package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.ModeloTransaccion;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;
import org.example.proyecto_final_cajero.Model.Singleton.SesionUsuario;
import org.example.proyecto_final_cajero.Model.Factory.TransaccionFactory;
import org.example.proyecto_final_cajero.Model.Strategy.StrategyTransaccion;
import org.example.proyecto_final_cajero.Model.Exception.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Controlador de la vista de transacciones.
 *
 * <p>Gestiona las operaciones bancarias del cliente activo: consulta de saldo,
 * retiro, depósito y transferencia. Delega la lógica de negocio al patrón
 * Strategy a través de {@link TransaccionFactory}, y captura las excepciones
 * personalizadas para mostrar mensajes claros al usuario.</p>
 *
 * <p>Incluye un panel de gráfica colapsable para no restar espacio
 * al formulario principal de operación.</p>
 */
public class TransaccionController {

    @FXML
    private Label tituloLabel;
    @FXML
    private Label resultadoLabel;
    @FXML
    private TextField montoField;
    @FXML
    private Button ejecutarBtn;
    @FXML
    private PieChart pieChart;
    @FXML
    private Label chartTituloLabel;
    @FXML
    private Button toggleChartBtn;

    private String tipo;
    private boolean chartVisible = false;

    /**
     * Configura el tipo de transacción y adapta la vista.
     *
     * @param tipo tipo de operación: SALDO, RETIRO, DEPOSITO o TRANSFERENCIA
     */
    public void setTipo(String tipo) {
        this.tipo = tipo;
        configurarVista();
        cargarChart();
    }

    /**
     * Adapta los textos y visibilidad de controles según el tipo de operación.
     */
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
            case "TRANSFERENCIA" -> {
                tituloLabel.setText("Transferir Dinero");
                montoField.setPromptText("Monto a transferir");
                ejecutarBtn.setText("Transferir");
            }
        }
    }

    /**
     * Carga los datos del PieChart con el resumen de movimientos del cliente.
     * La gráfica empieza oculta — el usuario la despliega si la necesita.
     */
    private void cargarChart() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        List<ModeloTransaccion> historial = sesion.getTransaccionDAO()
                .obtenerPorPin(sesion.getClienteActual().getPin());

        double retiros = historial.stream()
                .filter(t -> t.getTipo().contains("RETIRO") || t.getTipo().contains("_SAL"))
                .mapToDouble(ModeloTransaccion::getMonto).sum();
        double depositos = historial.stream()
                .filter(t -> t.getTipo().contains("DEPOSITO") || t.getTipo().contains("_ENT"))
                .mapToDouble(ModeloTransaccion::getMonto).sum();
        long consultas = historial.stream()
                .filter(t -> "CONSULTA".equals(t.getTipo())).count();

        pieChart.getData().clear();
        if (retiros > 0)
            pieChart.getData().add(new PieChart.Data("Salidas $" + String.format("%.0f", retiros), retiros));
        if (depositos > 0)
            pieChart.getData().add(new PieChart.Data("Entradas $" + String.format("%.0f", depositos), depositos));
        if (consultas > 0) pieChart.getData().add(new PieChart.Data("Consultas (" + consultas + ")", consultas));
        if (pieChart.getData().isEmpty()) pieChart.getData().add(new PieChart.Data("Sin movimientos", 1));

        chartTituloLabel.setText("Mis movimientos (" + historial.size() + " total)");
    }

    /**
     * Muestra u oculta el PieChart al presionar el botón de toggle.
     * Usa {@code managed} para que el layout se ajuste cuando está oculto.
     */
    @FXML
    private void handleToggleChart() {
        chartVisible = !chartVisible;
        pieChart.setVisible(chartVisible);
        pieChart.setManaged(chartVisible);
        toggleChartBtn.setText(chartVisible ? "▲ Ocultar" : "▼ Ver");
    }

    /**
     * Ejecuta la operación bancaria seleccionada.
     * Captura excepciones personalizadas y muestra mensajes descriptivos al usuario.
     */
    @FXML
    private void handleEjecutar() {
        SesionUsuario sesion = SesionUsuario.getInstancia();
        ModeloCliente cliente = sesion.getClienteActual();

        try {
            double monto = tipo.equals("SALDO") ? 0 : Double.parseDouble(montoField.getText());
            String pinDestino = null;

            if (tipo.equals("TRANSFERENCIA")) {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Transferencia");
                dialog.setHeaderText("Transferir fondos");
                dialog.setContentText("Ingrese el número de cuenta del destinatario:");
                Optional<String> result = dialog.showAndWait();
                if (result.isPresent() && !result.get().trim().isEmpty()) {
                    // Buscar PIN por número de cuenta destino
                    ModeloCliente destino = sesion.getClienteDAO()
                            .buscarPorNumeroCuenta(result.get().trim())
                            .orElse(null);
                    if (destino == null) {
                        mostrarError("La cuenta destino no existe.");
                        return;
                    }
                    pinDestino = destino.getPin();
                } else {
                    resultadoLabel.setText("Operación cancelada.");
                    return;
                }
            }
             // Aqui se manda llamar el factory+strategy
            StrategyTransaccion estrategia = TransaccionFactory.crearEstrategia(
                    tipo, monto, pinDestino,
                    sesion.getClienteDAO(),
                    sesion.getTransaccionDAO());

            estrategia.ejecutar(cliente);
            resultadoLabel.setStyle("-fx-text-fill: #276749;");
            resultadoLabel.setText(estrategia.getResultado());

            if (estrategia.esExitosa()) {
                preguntarPorTicket(cliente.getNombre(), estrategia.getDetalleTicket());
                montoField.clear();
            }
            cargarChart();

        } catch (MontoInvalidoException e) {
            e.getMessage();
            mostrarError(e.getMessage());
        } catch (FondosInsuficientesException e) {
            e.getMessage();
            mostrarError(e.getMessage());
        } catch (LimiteDiarioExcedidoException e) {
            e.getMessage();
            mostrarError(e.getMessage());
        } catch (CuentaNoEncontradaException e) {
            e.getMessage();
            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarError("Ingresa un monto válido.");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            mostrarError("Error inesperado. Intenta de nuevo.");
        }
    }

    /**
     * Muestra un mensaje de error en rojo en el label de resultado.
     *
     * @param mensaje texto a mostrar
     */
    private void mostrarError(String mensaje) {
        resultadoLabel.setStyle("-fx-text-fill: #C53030;");
        resultadoLabel.setText(mensaje);
    }

    /**
     * Pregunta al usuario si desea ver el comprobante de la operación.
     *
     * @param clienteNombre nombre del cliente para el ticket
     * @param detalle       detalle de la operación realizada
     */
    private void preguntarPorTicket(String clienteNombre, String detalle) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Comprobante");
        alert.setHeaderText("¿Desea imprimir su comprobante?");
        alert.setContentText("El ticket se mostrará en una nueva ventana.");
        Optional<ButtonType> resultado = alert.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            mostrarTicketVisual(clienteNombre, detalle);
        }
    }

    /**
     * Muestra una ventana modal con el comprobante de la operación.
     *
     * @param clienteNombre nombre del cliente
     * @param detalle       detalle formateado de la operación
     */
    private void mostrarTicketVisual(String clienteNombre, String detalle) {
        Stage stage = new Stage();
        stage.initModality(Modality.APPLICATION_MODAL);

        VBox box = new VBox(15);
        box.setStyle("-fx-background-color: #FAFAFA; -fx-padding: 30; -fx-border-color: #2B6CB0; -fx-border-width: 5; -fx-border-radius: 10; -fx-background-radius: 10;");

        Label bancoLabel = new Label("🏦 CAJERO AUTOMÁTICO 🏦");
        bancoLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1A365D;");

        Label fechaLabel = new Label("Fecha: " + LocalDateTime.now().withNano(0).toString().replace("T", " "));
        fechaLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #4A5568;");

        Label clienteLabel = new Label("Cliente: " + clienteNombre);
        clienteLabel.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: #2D3748;");

        Label detalleLabel = new Label(detalle);
        detalleLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #2B6CB0; -fx-background-color: #EBF4FF; -fx-padding: 15; -fx-background-radius: 8;");

        Button btnCerrar = new Button("Cerrar Comprobante");
        btnCerrar.setStyle("-fx-background-color: #E53E3E; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold; -fx-padding: 10 20; -fx-background-radius: 6;");
        btnCerrar.setOnAction(e -> stage.close());

        box.getChildren().addAll(bancoLabel, fechaLabel, new Separator(), clienteLabel, detalleLabel, new Separator(), btnCerrar);
        box.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(box, 350, 400));
        stage.setTitle("Ticket de Operación");
        stage.show();
    }

    /**
     * Regresa al menú principal del cajero.
     */
    @FXML
    private void handleRegresar() {
        try {
            Stage stage = (Stage) tituloLabel.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/menu-view.fxml",
                    "Cajero - Menú Principal", 800, 600);
        } catch (Exception e) {
            mostrarError("Error al regresar al menú.");
        }
    }
}