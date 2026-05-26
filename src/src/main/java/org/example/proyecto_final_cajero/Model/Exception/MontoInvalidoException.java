package org.example.proyecto_final_cajero.Model.Exception;

/**
 * Excepción lanzada cuando el monto ingresado por el cliente
 * no cumple las reglas de negocio (cero o negativo).
 *
 * <p>Se utiliza en {@code StrategyRetiro}, {@code StrategyDepositar}
 * y {@code StrategyTransferencia} antes de procesar cualquier operación.</p>
 */
public class MontoInvalidoException extends Exception {

    /**
     * Monto inválido que provocó el error.
     */
    private final double monto;

    /**
     * Construye la excepción indicando el monto rechazado.
     *
     * @param monto valor que fue considerado inválido
     */
    public MontoInvalidoException(double monto) {
        super(String.format(
                "Monto inválido: $%.2f. El monto debe ser mayor a cero.",
                monto));
        this.monto = monto;
    }

    /**
     * @return el monto inválido que provocó el error
     */
    public double getMonto() {
        return monto;
    }
}