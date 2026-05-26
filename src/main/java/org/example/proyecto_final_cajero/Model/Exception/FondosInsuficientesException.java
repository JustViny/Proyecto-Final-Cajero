package org.example.proyecto_final_cajero.Model.Exception;

/**
 * Excepción lanzada cuando el cliente intenta realizar una operación
 * que supera su saldo disponible.
 *
 * <p>Se utiliza en {@code StrategyRetiro} y {@code StrategyTransferencia}
 * para reemplazar validaciones silenciosas con manejo explícito de errores.</p>
 */
public class FondosInsuficientesException extends Exception {

    /**
     * Saldo disponible al momento del error.
     */
    private final double saldoActual;

    /**
     * Monto que se intentó operar.
     */
    private final double montoSolicitado;

    /**
     * Construye la excepción con el contexto de la operación fallida.
     *
     * @param saldoActual     saldo disponible en la cuenta del cliente
     * @param montoSolicitado monto que se intentó retirar o transferir
     */
    public FondosInsuficientesException(double saldoActual, double montoSolicitado) {
        super(String.format(
                "Fondos insuficientes. Saldo disponible: $%.2f | Monto solicitado: $%.2f",
                saldoActual, montoSolicitado));
        this.saldoActual = saldoActual;
        this.montoSolicitado = montoSolicitado;
    }

    /**
     * @return saldo disponible al momento del error
     */
    public double getSaldoActual() {
        return saldoActual;
    }

    /**
     * @return monto que se intentó operar
     */
    public double getMontoSolicitado() {
        return montoSolicitado;
    }
}