package org.example.proyecto_final_cajero.Model.Exception;

/**
 * Excepción lanzada cuando el cliente intenta retirar un monto
 * que supera el límite de retiro permitido por día.
 *
 * <p>Se utiliza en {@code StrategyRetiro} después de verificar
 * el total de retiros realizados en el día actual.</p>
 *
 * <p>El límite diario está definido como constante en {@code StrategyRetiro}
 * y actualmente es de $5,000.00.</p>
 */
public class LimiteDiarioExcedidoException extends Exception {

    /**
     * Límite máximo de retiro diario permitido.
     */
    private final double limitePermitido;

    /**
     * Total acumulado retirado en el día hasta el momento del error.
     */
    private final double montoAcumulado;

    /**
     * Construye la excepción con el contexto del límite diario excedido.
     *
     * @param limitePermitido límite máximo de retiro diario
     * @param montoAcumulado  total ya retirado en el día actual
     */
    public LimiteDiarioExcedidoException(double limitePermitido, double montoAcumulado) {
        super(String.format(
                "Límite diario excedido. Límite: $%.2f | Total retirado hoy: $%.2f",
                limitePermitido, montoAcumulado));
        this.limitePermitido = limitePermitido;
        this.montoAcumulado = montoAcumulado;
    }

    /**
     * @return el límite máximo de retiro diario
     */
    public double getLimitePermitido() {
        return limitePermitido;
    }

    /**
     * @return el total acumulado retirado en el día
     */
    public double getMontoAcumulado() {
        return montoAcumulado;
    }
}