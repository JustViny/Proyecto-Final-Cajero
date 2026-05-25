package org.example.proyecto_final_cajero.Model.Strategy;


import org.example.proyecto_final_cajero.Model.ModeloCliente;

/**
 * esta es la interfaz base para las operaciones.
 */
public interface StrategyTransaccion {
    /**
     * Lógica de la operación bancaria.
     */
    void ejecutar(ModeloCliente cliente);

    /**
     * Resultado de la transacción.
     */
    String getResultado();

    /**
     * Indicador de que la operación generó un comprobante.
     */
    boolean esExitosa();

    /**
     * Detalle para imprimir el ticket.
     */
    String getDetalleTicket();
}