package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.MySQL_Conexion;
import org.example.proyecto_final_cajero.Model.ModeloCliente;
import java.sql.*;

public class ClienteDAO_Impl implements ClienteDAO {

    private final Connection conexion;

    public ClienteDAO_Impl() {
        this.conexion = MySQL_Conexion.getInstancia().getConexion();
    }

    @Override
    public ModeloCliente buscarPorPin(String pin) {
        String sql = "SELECT * FROM clientes WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pin);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new ModeloCliente(
                        rs.getString("pin"),
                        rs.getString("nombre"),
                        rs.getDouble("saldo")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar cliente: " + e.getMessage());
        }
        return null;
    }

    @Override
    public void actualizarSaldo(String pin, double nuevoSaldo) {
        String sql = "UPDATE clientes SET saldo = ? WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDouble(1, nuevoSaldo);
            ps.setString(2, pin);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo: " + e.getMessage());
        }
    }
}