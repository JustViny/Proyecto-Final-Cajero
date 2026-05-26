package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.ClienteDAO_Impl;
import org.example.proyecto_final_cajero.Model.ModeloCliente;

import java.util.Optional;

/**
 * Controlador para la recuperación de información de cuenta.
 *
 * <p>Permite al usuario verificar que su cuenta existe ingresando
 * su número de cuenta de 7 dígitos. Muestra el nombre del titular
 * como confirmación. Usa {@link Optional} para manejar el resultado
 * sin retornos nulos.</p>
 */
public class RecuperarController {

    @FXML
    private TextField numeroCuentaField;
    @FXML
    private Label mensajeLabel;

    private final ClienteDAO clienteDAO = new ClienteDAO_Impl();

    /**
     * Busca la cuenta por número de cuenta y muestra el nombre del titular.
     * Usa {@link Optional} para manejar el caso de cuenta no encontrada.
     */
    @FXML
    private void handleBuscar() {
        String numeroCuenta = numeroCuentaField.getText().trim();
        if (numeroCuenta.isEmpty()) {
            mostrarError("Ingresa tu número de cuenta.");
            return;
        }

        Optional<ModeloCliente> resultado = clienteDAO.buscarPorNumeroCuenta(numeroCuenta);

        if (resultado.isPresent()) {
            ModeloCliente cliente = resultado.get();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Cuenta encontrada");
            alert.setHeaderText("Información de cuenta");
            alert.setContentText(
                    "🏦 Número de cuenta: " + cliente.getNumeroCuenta() + "\n\n" +
                            "👤 Titular: " + cliente.getNombre() + "\n\n" +
                            "🔑 Usa tu PIN para iniciar sesión.\n" +
                            "Si olvidaste tu PIN, contacta al administrador."
            );
            alert.showAndWait();
        } else {
            mostrarError("No se encontró ninguna cuenta con ese número.");
        }
    }

    /**
     * Muestra un mensaje de error en el label correspondiente.
     *
     * @param mensaje texto de error a mostrar
     */
    private void mostrarError(String mensaje) {
        mensajeLabel.setStyle("-fx-text-fill: #C53030;");
        mensajeLabel.setText(mensaje);
    }

    /**
     * Regresa a la pantalla de login.
     */
    @FXML
    private void handleRegresar() {
        try {
            Stage stage = (Stage) numeroCuentaField.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/login-view.fxml",
                    "Cajero - Login", 800, 600);
        } catch (Exception e) {
            mostrarError("Error al regresar.");
        }
    }
}