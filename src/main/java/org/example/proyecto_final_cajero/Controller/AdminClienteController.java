package org.example.proyecto_final_cajero.Controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.SesionAdmin;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;

public class AdminClienteController {

    @FXML private Label tituloLabel;
    @FXML private TextField pinField;
    @FXML private TextField nombreField;
    @FXML private TextField saldoField;
    @FXML private Label mensajeLabel;

    private ModeloCliente clienteEditar;
    private Runnable onGuardado;

    public void setCliente(ModeloCliente cliente) {
        this.clienteEditar = cliente;
        if (cliente != null) {
            tituloLabel.setText("Editar Cliente");
            pinField.setText(cliente.getPin());
            nombreField.setText(cliente.getNombre());
            saldoField.setText(String.format("%.2f", cliente.getSaldo()));
        } else {
            tituloLabel.setText("Nuevo Cliente");
        }
    }

    public void setOnGuardado(Runnable callback) {
        this.onGuardado = callback;
    }

    @FXML
    private void handleGuardar() {

        /**
         * encriptacion de pin para la base de datos
         */
        String pinPlano = pinField.getText();
        String pin = SeguridadUtil.getInstancia().encriptarSHA(pinPlano);
        String nombre = nombreField.getText().trim();
        String saldoStr = saldoField.getText().trim().replace(",", ".");

        if (pin.isEmpty() || nombre.isEmpty() || saldoStr.isEmpty()) {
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
            // Alta
            ok = SesionAdmin.getInstancia().getAdminDAO().crearCliente(pin, nombre, saldo);
            if (!ok) mensajeLabel.setText("Error: el PIN ya existe o hubo un problema.");
        } else {
            // Modificar datos
            ok = SesionAdmin.getInstancia().getAdminDAO().actualizarCliente(clienteEditar.getPin(), pin, nombre);
            if (ok) {
                ok = SesionAdmin.getInstancia().getAdminDAO().actualizarSaldo(pin, saldo);
            }
            if (!ok) mensajeLabel.setText("Error al actualizar el cliente.");
        }

        if (ok) {
            if (onGuardado != null) onGuardado.run();
            cerrar();
        }
    }

    @FXML
    private void handleCancelar() {
        cerrar();
    }

    private void cerrar() {
        ((Stage) pinField.getScene().getWindow()).close();
    }
}