package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloAdmin;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import java.util.List;

public interface AdminDAO {
    // ── Auth ──
    ModeloAdmin buscarPorCredenciales(String usuario, String password);

    // ── CRUD Clientes ──
    List<ModeloCliente> obtenerTodosClientes();
    boolean crearCliente(String pin, String nombre, double saldoInicial);
    boolean eliminarCliente(String pin);
    boolean actualizarCliente(String pinOriginal, String nuevoPin, String nuevoNombre);
    boolean actualizarSaldo(String pin, double nuevoSaldo);
}