package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloTransaccion;

import java.util.List;

/**
 * DAO de transacciones — extiende {@link GenericDAO} con operaciones
 * específicas del historial bancario.
 */
public interface TransaccionDAO extends GenericDAO<ModeloTransaccion, Integer> {

    /**
     * Registra un movimiento en el historial de transacciones.
     *
     * @param pin   PIN (hash SHA-256) del cliente
     * @param tipo  tipo de operación: RETIRO, DEPOSITO, CONSULTA, TRANSFERENCIA_SAL, TRANSFERENCIA_ENT
     * @param monto monto de la operación (0.0 para consultas)
     */
    void registrar(String pin, String tipo, double monto);

    /**
     * Obtiene el historial completo de transacciones de un cliente,
     * ordenado por fecha descendente.
     *
     * @param pin PIN (hash SHA-256) del cliente
     * @return lista de transacciones del cliente
     */
    List<ModeloTransaccion> obtenerPorPin(String pin);

    /**
     * Calcula el total acumulado de retiros del cliente en el día actual.
     * Se usa para validar el límite diario en {@code StrategyRetiro}.
     *
     * @param pin PIN (hash SHA-256) del cliente
     * @return suma de retiros realizados hoy
     */
    double obtenerTotalRetirosDia(String pin);

    @Override
    default ModeloTransaccion buscarPorId(Integer id) {
        return null;
    }

    @Override
    default List<ModeloTransaccion> obtenerTodos() {
        return null;
    }
}