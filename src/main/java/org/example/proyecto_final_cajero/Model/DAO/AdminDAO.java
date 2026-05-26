package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloAdmin;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import java.util.List;

/**
 * DAO del administrador -  usa la clase GenericDAO
 * CRUD de la base de datos
 */
public interface AdminDAO extends GenericDAO<ModeloCliente, String> {
    ModeloAdmin buscarPorCredenciales(String usuario, String password);
    boolean crearCliente(String pin, String nombre, double saldoInicial);
    boolean eliminarCliente(String pin);
    boolean actualizarCliente(String pinOriginal, String nuevoPin, String nuevoNombre);
    boolean actualizarSaldo(String pin, double nuevoSaldo);

    @Override default ModeloCliente buscarPorId(String id) { return null; }
}