package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloTransaccion;
import java.util.List;

/**
 * Interfaz DAO que usa la clase de GenericDAO para transacciones
 */
public interface TransaccionDAO extends GenericDAO<ModeloTransaccion, Integer> {
    void registrar(String pin, String tipo, double monto);
    List<ModeloTransaccion> obtenerPorPin(String pin);

    @Override default ModeloTransaccion buscarPorId(Integer id) { return null; }
    @Override default List<ModeloTransaccion> obtenerTodos() { return null; }
}