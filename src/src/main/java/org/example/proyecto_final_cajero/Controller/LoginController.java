package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;
import org.example.proyecto_final_cajero.Model.Singleton.SesionUsuario;
import org.example.proyecto_final_cajero.Model.Singleton.SesionAdmin;

/**
 * Controlador de la pantalla de inicio de sesión.
 *
 * <p>Gestiona dos flujos de autenticación:
 * <ul>
 *   <li>Usuario normal: número de cuenta (7 dígitos) + PIN cifrado con SHA-256.</li>
 *   <li>Administrador: usuario + contraseña cifrada con SHA-256.</li>
 * </ul>
 * Bloquea el acceso tras {@value #MAX_INTENTOS} intentos fallidos consecutivos.</p>
 */
public class LoginController {

    @FXML
    private TextField numeroCuentaField;
    @FXML
    private TextField usuarioAdminField;
    @FXML
    private PasswordField pinField;
    @FXML
    private Label mensajeLabel;

    private int intentos = 0;
    private static final int MAX_INTENTOS = 3;

    /**
     * Valida las credenciales ingresadas y redirige según el tipo de usuario.
     * Prioriza el acceso admin si el campo de usuario admin no está vacío.
     */
    @FXML
    private void handleLogin() {
        String pinLimpio = pinField.getText().trim();
        String pinCifrado = SeguridadUtil.getInstancia().encriptarSHA(pinLimpio);
        String usuarioAdmin = usuarioAdminField.getText().trim();

        if (!usuarioAdmin.isEmpty()) {
            if (SesionAdmin.getInstancia().login(usuarioAdmin, pinLimpio)) {
                abrirAdmin();
            } else {
                pinField.clear();
                mensajeLabel.setText("Credenciales de administrador incorrectas.");
            }
            return;
        }

        String numeroCuenta = numeroCuentaField.getText().trim();
        if (numeroCuenta.isEmpty()) {
            mensajeLabel.setText("Ingresa tu número de cuenta.");
            return;
        }

        SesionUsuario sesion = SesionUsuario.getInstancia();
        if (sesion.login(numeroCuenta, pinCifrado)) {
            abrirMenu();
        } else {
            intentos++;
            pinField.clear();
            if (intentos >= MAX_INTENTOS) {
                mensajeLabel.setText("Demasiados intentos. La aplicación ha sido bloqueada.");
                pinField.setDisable(true);
                numeroCuentaField.setDisable(true);
            } else {
                mensajeLabel.setText("Número de cuenta o PIN incorrecto. Intento "
                        + intentos + " de " + MAX_INTENTOS);
            }
        }
    }

    private void abrirMenu() {
        try {
            Stage stage = (Stage) pinField.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/menu-view.fxml",
                    "Cajero - Menú Principal", 800, 600);
        } catch (Exception e) {
            mensajeLabel.setText("Error al cargar el menú.");
        }
    }

    private void abrirAdmin() {
        try {
            Stage stage = (Stage) pinField.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/admin-view.fxml",
                    "Cajero - Panel de Administración", 1000, 680);
        } catch (Exception e) {
            mensajeLabel.setText("Error al cargar el panel admin.");
        }
    }

    /**
     * Abre la pantalla de registro de nueva cuenta.
     */
    @FXML
    private void handleCrearCuenta() {
        try {
            Stage stage = (Stage) pinField.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/registro-view.fxml",
                    "Cajero - Nueva Cuenta", 800, 600);
        } catch (Exception e) {
            mensajeLabel.setText("Error al abrir el registro.");
        }
    }

    /**
     * Abre la pantalla de recuperación de número de cuenta.
     */
    @FXML
    private void handleRecuperar() {
        try {
            Stage stage = (Stage) pinField.getScene().getWindow();
            SceneManager.cambiarEscena(stage,
                    "/org/example/proyecto_final_cajero/recuperar-view.fxml",
                    "Cajero - Recuperar Cuenta", 800, 600);
        } catch (Exception e) {
            mensajeLabel.setText("Error al abrir recuperación.");
        }
    }
}