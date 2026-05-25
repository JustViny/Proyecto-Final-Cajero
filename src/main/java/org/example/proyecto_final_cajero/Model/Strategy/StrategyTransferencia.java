package org.example.proyecto_final_cajero.Model.Strategy;


import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;

/**
 * Transferencias entre clientes.
 */
public class StrategyTransferencia implements StrategyTransaccion {
    private final double monto;
    private final String pinDestino;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private String resultado;
    private boolean exito = false;
    private String detalleTicket;

    public StrategyTransferencia(double monto, String pinDestino, ClienteDAO clienteDAO, TransaccionDAO transaccionDAO) {
        this.monto = monto;
        this.pinDestino = pinDestino;
        this.clienteDAO = clienteDAO;
        this.transaccionDAO = transaccionDAO;
    }

    @Override
    public void ejecutar(ModeloCliente cliente) {
        if (monto <= 0) { resultado = "El monto debe ser mayor a cero."; return; }
        if (monto > cliente.getSaldo()) { resultado = "Fondos insuficientes."; return; }

        ModeloCliente destino = clienteDAO.buscarPorId(pinDestino);
        if (destino == null) { resultado = "La cuenta destino no existe."; return; }

        double nuevoSaldoOrigen = cliente.getSaldo() - monto;
        cliente.setSaldo(nuevoSaldoOrigen);
        clienteDAO.actualizarSaldo(cliente.getPin(), nuevoSaldoOrigen);
        transaccionDAO.registrar(cliente.getPin(), "TRANSFERENCIA_SAL", monto);

        double nuevoSaldoDestino = destino.getSaldo() + monto;
        clienteDAO.actualizarSaldo(destino.getPin(), nuevoSaldoDestino);
        transaccionDAO.registrar(destino.getPin(), "TRANSFERENCIA_ENT", monto);

        resultado = "Transferencia exitosa a " + destino.getNombre();
        exito = true;
        detalleTicket = "Operación: TRANSFERENCIA\nDestinatario: " + destino.getNombre() + "\nMonto: $" + monto + "\nSu saldo actual: $" + nuevoSaldoOrigen;
    }

    @Override public String getResultado() { return resultado; }
    @Override public boolean esExitosa() { return exito; }
    @Override public String getDetalleTicket() { return detalleTicket; }
}