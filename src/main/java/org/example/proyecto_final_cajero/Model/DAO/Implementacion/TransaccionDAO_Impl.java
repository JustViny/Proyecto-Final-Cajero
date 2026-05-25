package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.TransaccionDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.MySQL_Conexion;
import org.example.proyecto_final_cajero.Model.ModeloTransaccion;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * aqui se implemeta lo de la clase TransaccionDAO - acciones del usuario en el cajero
 */

public class TransaccionDAO_Impl implements TransaccionDAO {

    private final Connection conexion;

    public TransaccionDAO_Impl() {
        this.conexion = MySQL_Conexion.getInstancia().getConexion();
    }

    @Override
    public void registrar(String pin, String tipo, double monto) {
        String sqlId = "SELECT id FROM clientes WHERE pin = ?";
        String sqlInsert = "INSERT INTO transacciones (cliente_id, tipo, monto) VALUES (?, ?, ?)";
        try {
            // Obtener cliente_id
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
            System.err.println("Error al registrar transacción: " + e.getMessage());
        }
    }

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
            System.err.println("Error al obtener transacciones: " + e.getMessage());
        }
        return lista;
    }
}
