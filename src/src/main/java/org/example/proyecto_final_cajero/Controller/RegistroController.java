package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.ClienteDAO_Impl;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;

/**
 * Controlador para el registro de nuevas cuentas bancarias.
 *
 * <p>Valida que el nombre no esté vacío, que el PIN sea exactamente
 * 4 dígitos numéricos y que ambas entradas coincidan antes de persistir
 * en la base de datos. Al completarse, muestra al usuario su número de
 * cuenta de 7 dígitos generado automáticamente.</p>
 */
public class RegistroController {

    @FXML
    private TextField nombreField;
    @FXML
    private PasswordField pinField;
    @FXML
    private PasswordField confirmarPinField;
    @FXML
    private Label mensajeLabel;

    private final ClienteDAO clienteDAO = new ClienteDAO_Impl();

    /**
     * Valida los datos ingresados y crea la cuenta en la base de datos.
     * Muestra el número de cuenta asignado al completarse el registro.
     */
    @FXML
    private void handleCrear() {
        String nombre = nombreField.getText().trim();
        String pin = pinField.getText().trim();
        String confirmarPin = confirmarPinField.getText().trim();

        if (nombre.isEmpty()) {
            mostrarError("El nombre no puede estar vacío.");
            return;
        }
        if (!pin.matches("\\d{4}")) {
            mostrarError("El PIN debe ser exactamente 4 dígitos numéricos.");
            return;
        }
        if (!pin.equals(confirmarPin)) {
            mostrarError("Los PINs no coinciden.");
            return;
        }

        String pinCifrado = SeguridadUtil.getInstancia().encriptarSHA(pin);
        String numeroCuenta = clienteDAO.crear(nombre, pinCifrado);

        if (numeroCuenta == null) {
            mostrarError("Error al crear la cuenta. Intenta de nuevo.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("¡Cuenta creada exitosamente!");
        alert.setHeaderText("Guarda este número — lo necesitarás para iniciar sesión");
        alert.setContentText(
                "👤 Titular: " + nombre + "\n\n" +
                        "🏦 Tu número de cuenta es:\n\n" +
                        "        " + numeroCuenta + "\n\n" +
                        "🔑 Úsalo junto con tu PIN para entrar al cajero.\n" +
                        "⚠️  Anótalo, no podrás verlo de nuevo aquí."
        );
        alert.showAndWait();
        handleRegresar();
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
            Stage stage = (Stage) nombreField.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/login-view.fxml",
                    "Cajero - Login", 800, 600);
        } catch (Exception e) {
            mostrarError("Error al regresar.");
        }
    }
}