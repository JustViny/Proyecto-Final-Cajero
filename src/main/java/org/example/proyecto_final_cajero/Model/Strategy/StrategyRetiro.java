package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;

/**
 * Retiros.
 */
public class StrategyRetiro implements StrategyTransaccion {
    private final double monto;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private String resultado;
    private boolean exito = false;
    private String detalleTicket;

    public StrategyRetiro(double monto, ClienteDAO clienteDAO, TransaccionDAO transaccionDAO) {
        this.monto = monto;
        this.clienteDAO = clienteDAO;
        this.transaccionDAO = transaccionDAO;
    }

    @Override
    public void ejecutar(ModeloCliente cliente) {
        if (monto <= 0) {
            resultado = "El monto debe ser mayor a cero.";
        } else if (monto > cliente.getSaldo()) {
            resultado = "Fondos insuficientes.";
        } else {
            double nuevoSaldo = cliente.getSaldo() - monto;
            cliente.setSaldo(nuevoSaldo);
            clienteDAO.actualizarSaldo(cliente.getPin(), nuevoSaldo);
            transaccionDAO.registrar(cliente.getPin(), "RETIRO", monto);
            resultado = "Retiro exitoso. Nuevo saldo: $" + String.format("%.2f", nuevoSaldo);
            exito = true;
            detalleTicket = "Operación: RETIRO\nMonto retirado: $" + monto + "\nSaldo final: $" + nuevoSaldo;
        }
    }

    @Override public String getResultado() { return resultado; }
    @Override public boolean esExitosa() { return exito; }
    @Override public String getDetalleTicket() { return detalleTicket; }
}