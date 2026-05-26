package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;
import org.example.proyecto_final_cajero.Model.Exception.CuentaNoEncontradaException;
import org.example.proyecto_final_cajero.Model.Exception.FondosInsuficientesException;
import org.example.proyecto_final_cajero.Model.Exception.MontoInvalidoException;

/**
 * Estrategia para realizar transferencias entre cuentas.
 *
 * <p>Valida que el monto sea positivo, que el cliente no se transfiera
 * a sí mismo, que la cuenta destino exista y que haya fondos suficientes.
 * La operación se ejecuta dentro de una transacción SQL atómica:
 * si falla el crédito al destino, el débito al origen se revierte.</p>
 */
public class StrategyTransferencia implements StrategyTransaccion {

    private final double monto;
    private final String pinDestino;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private String resultado;
    private boolean exito = false;
    private String detalleTicket;

    /**
     * @param monto          monto a transferir
     * @param pinDestino     PIN (hash SHA-256) de la cuenta destino
     * @param clienteDAO     DAO para actualizar saldos en BD
     * @param transaccionDAO DAO para registrar ambos movimientos en el historial
     */
    public StrategyTransferencia(double monto, String pinDestino,
                                 ClienteDAO clienteDAO, TransaccionDAO transaccionDAO) {
        this.monto = monto;
        this.pinDestino = pinDestino;
        this.clienteDAO = clienteDAO;
        this.transaccionDAO = transaccionDAO;
    }

    @Override
    public void ejecutar(ModeloCliente cliente)
            throws MontoInvalidoException,
            FondosInsuficientesException,
            CuentaNoEncontradaException {

        if (monto <= 0) {
            throw new MontoInvalidoException(monto);
        }

        if (cliente.getPin().equals(pinDestino)) {
            throw new CuentaNoEncontradaException("No puedes transferirte a tu propia cuenta.");
        }

        ModeloCliente destino = clienteDAO.buscarPorId(pinDestino);
        if (destino == null) {
            throw new CuentaNoEncontradaException(pinDestino);
        }

        if (monto > cliente.getSaldo()) {
            throw new FondosInsuficientesException(cliente.getSaldo(), monto);
        }

        // Operación atómica
        clienteDAO.transferir(cliente.getPin(), pinDestino, monto);

        double nuevoSaldoOrigen = cliente.getSaldo() - monto;
        cliente.setSaldo(nuevoSaldoOrigen);
        transaccionDAO.registrar(cliente.getPin(), "TRANSFERENCIA_SAL", monto);
        transaccionDAO.registrar(destino.getPin(), "TRANSFERENCIA_ENT", monto);

        resultado = "Transferencia exitosa a " + destino.getNombre();
        exito = true;
        detalleTicket = "Operación: TRANSFERENCIA\nDestinatario: " + destino.getNombre()
                + "\nMonto: $" + String.format("%.2f", monto)
                + "\nSu saldo actual: $" + String.format("%.2f", nuevoSaldoOrigen);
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