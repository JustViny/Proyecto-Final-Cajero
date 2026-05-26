package org.example.proyecto_final_cajero.Model.Exception;

/**
 * Excepción lanzada cuando no se encuentra una cuenta bancaria
 * con el identificador proporcionado.
 *
 * <p>Se utiliza en {@code StrategyTransferencia} al buscar la cuenta
 * destino, y en {@code SesionUsuario} al autenticar al cliente.</p>
 */
public class CuentaNoEncontradaException extends Exception {

    /**
     * Identificador de la cuenta que no fue encontrada.
     */
    private final String numeroCuenta;

    /**
     * Construye la excepción con el número de cuenta que causó el error.
     *
     * @param numeroCuenta identificador de la cuenta no encontrada
     */
    public CuentaNoEncontradaException(String numeroCuenta) {
        super("Cuenta no encontrada: " + numeroCuenta);
        this.numeroCuenta = numeroCuenta;
    }

    /**
     * @return el número de cuenta que no fue encontrado
     */
    public String getNumeroCuenta() {
        return numeroCuenta;
    }
}