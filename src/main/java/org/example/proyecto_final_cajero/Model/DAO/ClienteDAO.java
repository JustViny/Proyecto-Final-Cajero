package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import java.util.List;

/**
 * DAO del cliente -  usa la clase GenericDAO
 */
public interface ClienteDAO extends GenericDAO<ModeloCliente, String> {
    void actualizarSaldo(String pin, double nuevoSaldo);

    @Override default List<ModeloCliente> obtenerTodos() { return null; }
}