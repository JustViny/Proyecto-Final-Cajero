package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.AdminDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.MySQL_Conexion;
import org.example.proyecto_final_cajero.Model.ModeloAdmin;
import org.example.proyecto_final_cajero.Model.ModeloCliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AdminDAO_Impl implements AdminDAO {

    private final Connection conexion;

    public AdminDAO_Impl() {
        this.conexion = MySQL_Conexion.getInstancia().getConexion();
    }

    // ── Auth ──
    @Override
    public ModeloAdmin buscarPorCredenciales(String usuario, String password) {
        String sql = "SELECT id, usuario, nombre FROM admins WHERE usuario = ? AND password = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new ModeloAdmin(
                        rs.getInt("id"),
                        rs.getString("usuario"),
                        rs.getString("nombre")
                );
            }
        } catch (SQLException e) {
            System.err.println("Error al autenticar admin: " + e.getMessage());
        }
        return null;
    }

    // ── CRUD Clientes ──
    @Override
    public List<ModeloCliente> obtenerTodosClientes() {
        List<ModeloCliente> lista = new ArrayList<>();
        String sql = "SELECT pin, nombre, saldo FROM clientes ORDER BY nombre";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ModeloCliente(
                        rs.getString("pin"),
                        rs.getString("nombre"),
                        rs.getDouble("saldo")
                ));
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener clientes: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public boolean crearCliente(String pin, String nombre, double saldoInicial) {
        String sql = "INSERT INTO clientes (pin, nombre, saldo) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pin);
            ps.setString(2, nombre);
            ps.setDouble(3, saldoInicial);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error al crear cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminarCliente(String pin) {
        String sqlTx = "DELETE FROM transacciones WHERE cliente_id = (SELECT id FROM clientes WHERE pin = ?)";
        String sqlCl = "DELETE FROM clientes WHERE pin = ?";
        try {
            PreparedStatement psTx = conexion.prepareStatement(sqlTx);
            psTx.setString(1, pin);
            psTx.executeUpdate();

            PreparedStatement psCl = conexion.prepareStatement(sqlCl);
            psCl.setString(1, pin);
            return psCl.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al eliminar cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizarCliente(String pinOriginal, String nuevoPin, String nuevoNombre) {
        String sql = "UPDATE clientes SET pin = ?, nombre = ? WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nuevoPin);
            ps.setString(2, nuevoNombre);
            ps.setString(3, pinOriginal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar cliente: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean actualizarSaldo(String pin, double nuevoSaldo) {
        String sql = "UPDATE clientes SET saldo = ? WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDouble(1, nuevoSaldo);
            ps.setString(2, pin);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error al actualizar saldo: " + e.getMessage());
            return false;
        }
    }
}