package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.Exception.*;

/**
 * Interfaz base del patrón Strategy para operaciones bancarias.
 *
 * <p>Cada implementación encapsula el comportamiento de una operación
 * distinta: consulta, retiro, depósito o transferencia. El controlador
 * trabaja siempre contra esta interfaz, sin conocer la operación concreta.</p>
 *
 * <p>Los métodos {@code ejecutar} lanzan excepciones personalizadas en lugar
 * de retornar strings de error, permitiendo un manejo explícito y tipado.</p>
 */
public interface StrategyTransaccion {

    /**
     * Ejecuta la operación bancaria sobre el cliente activo.
     *
     * @param cliente cliente sobre quien se ejecuta la operación
     * @throws FondosInsuficientesException  si el saldo es menor al monto solicitado
     * @throws MontoInvalidoException        si el monto es cero o negativo
     * @throws CuentaNoEncontradaException   si la cuenta destino no existe (transferencia)
     * @throws LimiteDiarioExcedidoException si se supera el límite diario de retiro
     */
    void ejecutar(ModeloCliente cliente)
            throws FondosInsuficientesException,
            MontoInvalidoException,
            CuentaNoEncontradaException,
            LimiteDiarioExcedidoException;

    /**
     * @return mensaje descriptivo del resultado de la operación
     */
    String getResultado();

    /**
     * @return {@code true} si la operación fue exitosa y genera comprobante
     */
    boolean esExitosa();

    /**
     * @return detalle formateado para imprimir en el ticket
     */
    String getDetalleTicket();
}