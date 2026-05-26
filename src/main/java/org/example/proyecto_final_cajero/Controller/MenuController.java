package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.Singleton.SesionUsuario;

/**
 * Controlador del menú principal del cajero.
 *
 * <p>Muestra las opciones disponibles para el cliente autenticado
 * y navega a la vista correspondiente según la operación seleccionada.</p>
 */
public class MenuController {

    @FXML
    private Label bienvenidaLabel;

    /**
     * Inicializa la vista con el nombre del cliente activo.
     */
    @FXML
    public void initialize() {
        String nombre = SesionUsuario.getInstancia().getClienteActual().getNombre();
        bienvenidaLabel.setText("Bienvenido, " + nombre);
    }

    @FXML
    private void handleConsultarSaldo() {
        abrirTransaccion("SALDO");
    }

    @FXML
    private void handleRetiro() {
        abrirTransaccion("RETIRO");
    }

    @FXML
    private void handleDeposito() {
        abrirTransaccion("DEPOSITO");
    }

    @FXML
    private void handleTransferencia() {
        abrirTransaccion("TRANSFERENCIA");
    }

    /**
     * Abre el historial de movimientos del cliente.
     */
    @FXML
    private void handleHistorial() {
        try {
            Stage stage = (Stage) bienvenidaLabel.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/historial-view.fxml",
                    "Cajero - Mis Movimientos", 800, 600);
        } catch (Exception e) {
            bienvenidaLabel.setText("Error al abrir historial.");
        }
    }

    /**
     * Cierra la sesión y regresa al login.
     */
    @FXML
    private void handleSalir() {
        SesionUsuario.getInstancia().cerrarSesion();
        try {
            Stage stage = (Stage) bienvenidaLabel.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/login-view.fxml",
                    "Cajero - Login", 800, 600);
        } catch (Exception e) {
            bienvenidaLabel.setText("Error al cerrar sesión.");
        }
    }

    /**
     * Navega a la vista de transacciones con el tipo especificado.
     *
     * @param tipo tipo de operación: SALDO, RETIRO, DEPOSITO o TRANSFERENCIA
     */
    private void abrirTransaccion(String tipo) {
        try {
            Stage stage = (Stage) bienvenidaLabel.getScene().getWindow();
            FXMLLoader loader = SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/transaccion-view.fxml",
                    "Cajero - " + tipo, 800, 600);
            TransaccionController tc = loader.getController();
            tc.setTipo(tipo);
        } catch (Exception e) {
            bienvenidaLabel.setText("Error al abrir " + tipo + ".");
        }
    }
}