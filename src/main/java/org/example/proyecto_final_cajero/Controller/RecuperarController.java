package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.ClienteDAO_Impl;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;

import java.util.Optional;

/**
 * Controlador para el restablecimiento de PIN.
 *
 * <p>Permite al usuario restablecer su PIN ingresando su número de cuenta,
 * un nuevo PIN de 4 dígitos y su confirmación. Valida que la cuenta exista
 * antes de actualizar. Usa {@link Optional} para manejar el resultado
 * de la búsqueda sin retornos nulos.</p>
 */
public class RecuperarController {

    @FXML
    private TextField numeroCuentaField;
    @FXML
    private PasswordField pinNuevoField;
    @FXML
    private PasswordField pinConfirmarField;
    @FXML
    private Label mensajeLabel;

    private final ClienteDAO clienteDAO = new ClienteDAO_Impl();

    /**
     * Valida los datos e intenta restablecer el PIN del cliente.
     * Verifica que la cuenta exista, que el PIN sea de 4 dígitos
     * y que ambas entradas coincidan antes de actualizar en BD.
     */
    @FXML
    private void handleRestablecer() {
        String numeroCuenta = numeroCuentaField.getText().trim();
        String pinNuevo = pinNuevoField.getText().trim();
        String pinConfirmar = pinConfirmarField.getText().trim();

        if (numeroCuenta.isEmpty()) {
            mostrarError("Ingresa tu número de cuenta.");
            return;
        }
        if (!pinNuevo.matches("\\d{4}")) {
            mostrarError("El PIN debe ser exactamente 4 dígitos numéricos.");
            return;
        }
        if (!pinNuevo.equals(pinConfirmar)) {
            mostrarError("Los PINs no coinciden.");
            return;
        }

        // Verificar que la cuenta existe
        Optional<ModeloCliente> cliente = clienteDAO.buscarPorNumeroCuenta(numeroCuenta);
        if (cliente.isEmpty()) {
            mostrarError("No se encontró ninguna cuenta con ese número.");
            return;
        }

        // Actualizar PIN cifrado
        String pinCifrado = SeguridadUtil.getInstancia().encriptarSHA(pinNuevo);
        boolean ok = clienteDAO.actualizarPin(numeroCuenta, pinCifrado);

        if (ok) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("PIN restablecido");
            alert.setHeaderText("¡PIN actualizado exitosamente!");
            alert.setContentText(
                    "👤 Titular: " + cliente.get().getNombre() + "\n\n" +
                            "🔑 Tu PIN ha sido actualizado.\n" +
                            "Ya puedes iniciar sesión con tu nuevo PIN."
            );
            alert.showAndWait();
            handleRegresar();
        } else {
            mostrarError("Error al actualizar el PIN. Intenta de nuevo.");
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