package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;

/**
 * consultar saldo.
 */
public class StrategyConsultarSaldo implements StrategyTransaccion {
    private final TransaccionDAO transaccionDAO;
    private String resultado;

    public StrategyConsultarSaldo(TransaccionDAO transaccionDAO) {
        this.transaccionDAO = transaccionDAO;
    }

    @Override
    public void ejecutar(ModeloCliente cliente) {
        resultado = "Su saldo actual es: $" + String.format("%.2f", cliente.getSaldo());
        transaccionDAO.registrar(cliente.getPin(), "CONSULTA", 0.0);
    }

    @Override public String getResultado() { return resultado; }
    @Override public boolean esExitosa() { return false; } // No genera ticket
    @Override public String getDetalleTicket() { return ""; }
}