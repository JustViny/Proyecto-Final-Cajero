package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;
import org.example.proyecto_final_cajero.Model.Exception.MontoInvalidoException;

/**
 * Estrategia para realizar depósitos en la cuenta activa.
 *
 * <p>Valida que el monto sea positivo, suma el monto al saldo actual
 * y registra la operación en el historial de transacciones.</p>
 */
public class StrategyDepositar implements StrategyTransaccion {

    private final double monto;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private String resultado;
    private boolean exito = false;
    private String detalleTicket;

    /**
     * @param monto          monto a depositar
     * @param clienteDAO     DAO para actualizar el saldo en BD
     * @param transaccionDAO DAO para registrar el depósito en el historial
     */
    public StrategyDepositar(double monto, ClienteDAO clienteDAO, TransaccionDAO transaccionDAO) {
        this.monto = monto;
        this.clienteDAO = clienteDAO;
        this.transaccionDAO = transaccionDAO;
    }

    @Override
    public void ejecutar(ModeloCliente cliente) throws MontoInvalidoException {
        if (monto <= 0) {
            throw new MontoInvalidoException(monto);
        }

        double nuevoSaldo = cliente.getSaldo() + monto;
        cliente.setSaldo(nuevoSaldo);
        clienteDAO.actualizarSaldo(cliente.getPin(), nuevoSaldo);
        transaccionDAO.registrar(cliente.getPin(), "DEPOSITO", monto);

        resultado = "Depósito exitoso. Nuevo saldo: $" + String.format("%.2f", nuevoSaldo);
        exito = true;
        detalleTicket = "Operación: DEPÓSITO\nMonto depositado: $"
                + String.format("%.2f", monto)
                + "\nSaldo final: $" + String.format("%.2f", nuevoSaldo);
    }

    @Override
    public String getResultado() {
        return resultado;
    }

    @Override
    public boolean esExitosa() {
        return exito;
    }

    @Override
    public String getDetalleTicket() {
        return detalleTicket;
    }
}