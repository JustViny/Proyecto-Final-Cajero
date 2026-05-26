package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.AdminDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.Posgres_Conexion;
import org.example.proyecto_final_cajero.Model.ModeloAdmin;
import org.example.proyecto_final_cajero.Model.ModeloCliente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementación JDBC de {@link AdminDAO}.
 * Gestiona las operaciones administrativas sobre clientes y credenciales de admin.
 */
public class AdminDAO_Impl implements AdminDAO {

    private final Connection conexion;

    public AdminDAO_Impl() {
        this.conexion = Posgres_Conexion.getInstancia().getConexion();
    }

    /**
     * Busca un administrador por usuario y contraseña cifrada.
     *
     * @param usuario  nombre de usuario del administrador
     * @param password contraseña cifrada con SHA-256
     * @return instancia de {@link ModeloAdmin} si las credenciales son correctas,
     * o {@code null} si no coinciden
     */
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
                        rs.getString("nombre"));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    /**
     * Obtiene la lista completa de clientes registrados, ordenada por nombre.
     *
     * @return lista de clientes, o lista vacía si no hay ninguno
     */
    @Override
    public List<ModeloCliente> obtenerTodos() {
        List<ModeloCliente> lista = new ArrayList<>();
        String sql = "SELECT id, numero_cuenta, pin, nombre, saldo FROM clientes ORDER BY nombre";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new ModeloCliente(
                        rs.getInt("id"),
                        rs.getString("numero_cuenta"),
                        rs.getString("pin"),
                        rs.getString("nombre"),
                        rs.getDouble("saldo")));
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return lista;
    }

    /**
     * Crea un nuevo cliente desde el panel de administración.
     * El número de cuenta es generado automáticamente por PostgreSQL.
     *
     * @param pin          PIN ya cifrado con SHA-256
     * @param nombre       nombre del titular
     * @param saldoInicial saldo inicial de la cuenta
     * @return {@code true} si se creó correctamente, {@code false} si hubo error
     */
    @Override
    public boolean crearCliente(String pin, String nombre, double saldoInicial) {
        String sql = "INSERT INTO clientes (numero_cuenta, pin, nombre, saldo) " +
                "VALUES (generar_numero_cuenta(), ?, ?, ?)";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pin);
            ps.setString(2, nombre);
            ps.setDouble(3, saldoInicial);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    /**
     * Elimina un cliente y todas sus transacciones asociadas.
     *
     * @param pin PIN (hash SHA-256) del cliente a eliminar
     * @return {@code true} si se eliminó correctamente
     */
    @Override
    public boolean eliminarCliente(String pin) {
        String sqlTx = "DELETE FROM transacciones WHERE cliente_id = " +
                "(SELECT id FROM clientes WHERE pin = ?)";
        String sqlCl = "DELETE FROM clientes WHERE pin = ?";
        try {
            try (PreparedStatement ps = conexion.prepareStatement(sqlTx)) {
                ps.setString(1, pin);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conexion.prepareStatement(sqlCl)) {
                ps.setString(1, pin);
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza el nombre de un cliente.
     *
     * @param pinOriginal PIN actual del cliente
     * @param nuevoPin    nuevo PIN (puede ser el mismo si no cambia)
     * @param nuevoNombre nuevo nombre del titular
     * @return {@code true} si se actualizó correctamente
     */
    @Override
    public boolean actualizarCliente(String pinOriginal, String nuevoPin, String nuevoNombre) {
        String sql = "UPDATE clientes SET pin = ?, nombre = ? WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nuevoPin);
            ps.setString(2, nuevoNombre);
            ps.setString(3, pinOriginal);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    /**
     * Actualiza el saldo de un cliente desde el panel de administración.
     *
     * @param pin        PIN (hash SHA-256) del cliente
     * @param nuevoSaldo nuevo saldo a establecer
     * @return {@code true} si se actualizó correctamente
     */
    @Override
    public boolean actualizarSaldo(String pin, double nuevoSaldo) {
        String sql = "UPDATE clientes SET saldo = ? WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDouble(1, nuevoSaldo);
            ps.setString(2, pin);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println(e.getMessage());
            return false;
        }
    }
}