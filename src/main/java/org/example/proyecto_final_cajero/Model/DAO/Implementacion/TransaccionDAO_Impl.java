package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.Posgres_Conexion;
import org.example.proyecto_final_cajero.Model.ModeloTransaccion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de {@link TransaccionDAO}.
 * Gestiona el historial de transacciones en PostgreSQL.
 */
public class TransaccionDAO_Impl implements TransaccionDAO {

    private final Connection conexion;

    public TransaccionDAO_Impl() {
        this.conexion = Posgres_Conexion.getInstancia().getConexion();
    }

    /**
     * Registra un movimiento en el historial.
     *
     * @param pin   PIN (hash SHA-256) del cliente
     * @param tipo  tipo de operación
     * @param monto monto de la operación
     */
    @Override
    public void registrar(String pin, String tipo, double monto) {
        String sqlId = "SELECT id FROM clientes WHERE pin = ?";
        String sqlInsert = "INSERT INTO transacciones (cliente_id, tipo, monto) VALUES (?, ?, ?)";
        try {
            PreparedStatement psId = conexion.prepareStatement(sqlId);
            psId.setString(1, pin);
            ResultSet rs = psId.executeQuery();
            if (rs.next()) {
                int clienteId = rs.getInt("id");
                PreparedStatement psInsert = conexion.prepareStatement(sqlInsert);
                psInsert.setInt(1, clienteId);
                psInsert.setString(2, tipo);
                psInsert.setDouble(3, monto);
                psInsert.executeUpdate();
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Obtiene el historial completo de un cliente ordenado por fecha descendente.
     *
     * @param pin PIN (hash SHA-256) del cliente
     * @return lista de transacciones del cliente
     */
    @Override
    public List<ModeloTransaccion> obtenerPorPin(String pin) {
        List<ModeloTransaccion> lista = new ArrayList<>();
        String sql = """
                    SELECT t.id, t.tipo, t.monto, t.fecha
                    FROM transacciones t
                    JOIN clientes c ON t.cliente_id = c.id
                    WHERE c.pin = ?
                    ORDER BY t.fecha DESC
                """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pin);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(new ModeloTransaccion(
                        rs.getInt("id"),
                        rs.getString("tipo"),
                        rs.getDouble("monto"),
                        rs.getTimestamp("fecha").toLocalDateTime()
                ));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return lista;
    }

    /**
     * Calcula el total acumulado de retiros del cliente en el día actual.
     *
     * @param pin PIN (hash SHA-256) del cliente
     * @return suma de retiros realizados hoy, o 0.0 si no hay ninguno
     */
    @Override
    public double obtenerTotalRetirosDia(String pin) {
        String sql = """
                    SELECT COALESCE(SUM(t.monto), 0)
                    FROM transacciones t
                    JOIN clientes c ON t.cliente_id = c.id
                    WHERE c.pin = ?
                      AND t.tipo = 'RETIRO'
                      AND DATE(t.fecha) = CURRENT_DATE
                """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pin);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return 0.0;
    }
}