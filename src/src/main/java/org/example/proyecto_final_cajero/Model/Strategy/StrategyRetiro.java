package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;
import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;
import org.example.proyecto_final_cajero.Model.Exception.FondosInsuficientesException;
import org.example.proyecto_final_cajero.Model.Exception.LimiteDiarioExcedidoException;
import org.example.proyecto_final_cajero.Model.Exception.MontoInvalidoException;

/**
 * Estrategia para realizar retiros de efectivo.
 *
 * <p>Valida en orden: monto válido → límite diario → fondos suficientes.
 * Si todas las validaciones pasan, descuenta el monto del saldo y registra
 * la transacción en el historial.</p>
 *
 * <p>El límite diario de retiro es de {@value #LIMITE_DIARIO} pesos.</p>
 */
public class StrategyRetiro implements StrategyTransaccion {

    /**
     * Límite máximo de retiro acumulado por día.
     */
    public static final double LIMITE_DIARIO = 5000.0;

    private final double monto;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private String resultado;
    private boolean exito = false;
    private String detalleTicket;

    /**
     * @param monto          monto a retirar
     * @param clienteDAO     DAO para actualizar el saldo en BD
     * @param transaccionDAO DAO para registrar el retiro en el historial
     */
    public StrategyRetiro(double monto, ClienteDAO clienteDAO, TransaccionDAO transaccionDAO) {
        this.monto = monto;
        this.clienteDAO = clienteDAO;
        this.transaccionDAO = transaccionDAO;
    }

    @Override
    public void ejecutar(ModeloCliente cliente)
            throws MontoInvalidoException,
            LimiteDiarioExcedidoException,
            FondosInsuficientesException {

        if (monto <= 0) {
            throw new MontoInvalidoException(monto);
        }

        double retiradoHoy = transaccionDAO.obtenerTotalRetirosDia(cliente.getPin());
        if (retiradoHoy + monto > LIMITE_DIARIO) {
            throw new LimiteDiarioExcedidoException(LIMITE_DIARIO, retiradoHoy);
        }

        if (monto > cliente.getSaldo()) {
            throw new FondosInsuficientesException(cliente.getSaldo(), monto);
        }

        double nuevoSaldo = cliente.getSaldo() - monto;
        cliente.setSaldo(nuevoSaldo);
        clienteDAO.actualizarSaldo(cliente.getPin(), nuevoSaldo);
        transaccionDAO.registrar(cliente.getPin(), "RETIRO", monto);

        resultado = "Retiro exitoso. Nuevo saldo: $" + String.format("%.2f", nuevoSaldo);
        exito = true;
        detalleTicket = "Operación: RETIRO\nMonto retirado: $"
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