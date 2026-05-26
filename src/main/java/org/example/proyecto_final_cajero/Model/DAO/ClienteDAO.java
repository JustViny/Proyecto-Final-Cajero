package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloCliente;

import java.util.List;
import java.util.Optional;

/**
 * DAO del cliente — extiende {@link GenericDAO} con operaciones específicas
 * de cuenta bancaria.
 *
 * <p>El identificador público del cliente es el {@code numeroCuenta} (7 dígitos).
 * El {@code pin} (SHA-256) se usa como clave de búsqueda interna en varias
 * operaciones de saldo y transacciones.</p>
 */
public interface ClienteDAO extends GenericDAO<ModeloCliente, String> {

    /**
     * Actualiza el saldo de un cliente en la base de datos.
     *
     * @param pin        PIN (hash SHA-256) que identifica al cliente
     * @param nuevoSaldo nuevo saldo a establecer
     */
    void actualizarSaldo(String pin, double nuevoSaldo);

    /**
     * Transfiere un monto entre dos cuentas de forma atómica.
     * Si cualquier operación falla, se hace rollback completo.
     *
     * @param pinOrigen  PIN del cliente que envía
     * @param pinDestino PIN del cliente que recibe
     * @param monto      monto a transferir
     */
    void transferir(String pinOrigen, String pinDestino, double monto);

    /**
     * Crea una cuenta nueva en la base de datos.
     * El número de cuenta es generado automáticamente por PostgreSQL.
     *
     * @param nombre nombre del titular
     * @param pin    PIN ya cifrado con SHA-256
     * @return número de cuenta de 7 dígitos asignado, o {@code null} si hubo error
     */
    String crear(String nombre, String pin);

    /**
     * Busca un cliente por nombre exacto.
     * Usa {@link Optional} para evitar retornos nulos.
     *
     * @param nombre nombre del titular
     * @return {@code Optional} con el cliente, o vacío si no existe
     */
    Optional<ModeloCliente> buscarPorNombre(String nombre);

    /**
     * Autentica un cliente verificando número de cuenta y PIN simultáneamente.
     * Usado en el login para validar ambos campos a la vez.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @param pinCifrado   PIN cifrado con SHA-256
     * @return {@code Optional} con el cliente si las credenciales son correctas,
     * o vacío si no coinciden
     */
    Optional<ModeloCliente> buscarPorNumeroCuenta(String numeroCuenta, String pinCifrado);

    @Override
    default List<ModeloCliente> obtenerTodos() {
        return null;
    }

    /**
     * Busca un cliente solo por su número de cuenta, sin verificar PIN.
     * Usado en recuperación para confirmar que la cuenta existe.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @return {@code Optional} con el cliente, o vacío si no existe
     */
    Optional<ModeloCliente> buscarPorNumeroCuenta(String numeroCuenta);

    /**
     * Actualiza el PIN de un cliente identificado por su número de cuenta.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @param nuevoPin     nuevo PIN cifrado con SHA-256
     * @return {@code true} si se actualizó correctamente
     */
    boolean actualizarPin(String numeroCuenta, String nuevoPin);
}