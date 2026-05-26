package org.example.proyecto_final_cajero.Model.Factory;

import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;
import org.example.proyecto_final_cajero.Model.Strategy.*;

/**
 * Patrón Factory - instancia transacciones de forma dinamica
 *
 * Transacción según el tipo:
 * @param tipo Tipo de transacción (SALDO, RETIRO, DEPOSITO, TRANSFERENCIA).
 * @param monto Cantidad de dinero a manipular
 * @param pinDestino PIN de destinatario (solo para transferencias).
 * @param clienteDAO Objeto DAO de cliente.
 * @param transaccionDAO Objeto DAO de transacciones.
 * @return Estrategia a ejecutar.
 */
public class TransaccionFactory {

    public static StrategyTransaccion crearEstrategia(String tipo, double monto, String pinDestino, ClienteDAO clienteDAO, TransaccionDAO transaccionDAO) {
        return switch (tipo) {
            case "SALDO" -> new StrategyConsultarSaldo(transaccionDAO);
            case "RETIRO" -> new StrategyRetiro(monto, clienteDAO, transaccionDAO);
            case "DEPOSITO" -> new StrategyDepositar(monto, clienteDAO, transaccionDAO);
            case "TRANSFERENCIA" -> new StrategyTransferencia(monto, pinDestino, clienteDAO, transaccionDAO);
            default -> throw new IllegalArgumentException("Transacción no soportada: " + tipo);
        };
    }
}