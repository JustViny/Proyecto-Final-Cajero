package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.Singleton.SesionAdmin;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;

/**
 * Controlador del formulario de alta y edición de clientes.
 *
 * <p>Se abre como ventana modal desde {@link AdminController}.
 * Al editar, el campo PIN se deshabilita para evitar mostrar el hash al admin.</p>
 */
public class AdminClienteController {

    @FXML
    private Label tituloLabel;
    @FXML
    private TextField pinField;
    @FXML
    private TextField nombreField;
    @FXML
    private TextField saldoField;
    @FXML
    private Label mensajeLabel;

    private ModeloCliente clienteEditar;
    private Runnable onGuardado;

    /**
     * Configura el formulario según si se está creando o editando un cliente.
     *
     * @param cliente cliente a editar, o {@code null} para alta nueva
     */
    public void setCliente(ModeloCliente cliente) {
        this.clienteEditar = cliente;
        if (cliente != null) {
            tituloLabel.setText("Editar Cliente");
            pinField.setText("(PIN cifrado — no editable)");
            pinField.setDisable(true);
            nombreField.setText(cliente.getNombre());
            saldoField.setText(String.format("%.2f", cliente.getSaldo()));
        } else {
            tituloLabel.setText("Nuevo Cliente");
            pinField.setDisable(false);
        }
    }

    /**
     * Registra el callback que se ejecuta tras guardar exitosamente.
     *
     * @param callback función a ejecutar después de guardar
     */
    public void setOnGuardado(Runnable callback) {
        this.onGuardado = callback;
    }

    /**
     * Valida los campos y persiste el cliente en la base de datos.
     * Cifra el PIN con SHA-256 antes de guardarlo.
     */
    @FXML
    private void handleGuardar() {
        String nombre = nombreField.getText().trim();
        String saldoStr = saldoField.getText().trim().replace(",", ".");

        if (nombre.isEmpty() || saldoStr.isEmpty()) {
            mensajeLabel.setText("Todos los campos son obligatorios.");
            return;
        }

        double saldo;
        try {
            saldo = Double.parseDouble(saldoStr);
            if (saldo < 0) {
                mensajeLabel.setText("El saldo no puede ser negativo.");
                return;
            }
        } catch (NumberFormatException e) {
            mensajeLabel.setText("El saldo debe ser un número válido.");
            return;
        }

        boolean ok;
        if (clienteEditar == null) {
            // Alta nueva — cifrar PIN
            String pinPlano = pinField.getText().trim();
            if (pinPlano.isEmpty()) {
                mensajeLabel.setText("El PIN es obligatorio.");
                return;
            }
            String pinCifrado = SeguridadUtil.getInstancia().encriptarSHA(pinPlano);
            ok = SesionAdmin.getInstancia().getAdminDAO().crearCliente(pinCifrado, nombre, saldo);
            if (!ok) mensajeLabel.setText("Error: el PIN ya existe o hubo un problema.");
        } else {
            // Edición — solo nombre y saldo
            ok = SesionAdmin.getInstancia().getAdminDAO()
                    .actualizarCliente(clienteEditar.getPin(), clienteEditar.getPin(), nombre);
            if (ok) ok = SesionAdmin.getInstancia().getAdminDAO()
                    .actualizarSaldo(clienteEditar.getPin(), saldo);
            if (!ok) mensajeLabel.setText("Error al actualizar el cliente.");
        }

        if (ok) {
            if (onGuardado != null) onGuardado.run();
            cerrar();
        }
    }

    /**
     * Cierra el formulario sin guardar.
     */
    @FXML
    private void handleCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) nombreField.getScene().getWindow()).close();
    }
}