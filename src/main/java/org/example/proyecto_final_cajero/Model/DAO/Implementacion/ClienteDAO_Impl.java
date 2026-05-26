package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.ClienteDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.Posgres_Conexion;
import org.example.proyecto_final_cajero.Model.ModeloCliente;

import java.sql.*;
import java.util.Optional;

/**
 * Implementación JDBC de {@link ClienteDAO}.
 * Gestiona la persistencia de clientes en MySQL.
 */
public class ClienteDAO_Impl implements ClienteDAO {

    private final Connection conexion;

    public ClienteDAO_Impl() {
        this.conexion = Posgres_Conexion.getInstancia().getConexion();
    }

    /**
     * Busca un cliente por su PIN (hash SHA-256).
     *
     * @param pin hash SHA-256 del PIN
     * @return cliente encontrado, o {@code null} si no existe
     */
    @Override
    public ModeloCliente buscarPorId(String pin) {
        String sql = "SELECT * FROM clientes WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, pin);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapear(rs);
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al buscar cliente: " + e.getMessage());
        }
        return null;
    }

    /**
     * Actualiza el saldo de un cliente identificado por su PIN.
     *
     * @param pin        PIN (hash SHA-256) del cliente
     * @param nuevoSaldo nuevo saldo a establecer
     */
    @Override
    public void actualizarSaldo(String pin, double nuevoSaldo) {
        String sql = "UPDATE clientes SET saldo = ? WHERE pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setDouble(1, nuevoSaldo);
            ps.setString(2, pin);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al actualizar saldo: " + e.getMessage());
        }
    }

    /**
     * Transfiere un monto entre dos cuentas de forma atómica.
     * Usa una transacción SQL con rollback automático en caso de error.
     *
     * @param pinOrigen  PIN del cliente que envía
     * @param pinDestino PIN del cliente que recibe
     * @param monto      monto a transferir
     */
    @Override
    public void transferir(String pinOrigen, String pinDestino, double monto) {
        String sqlDebito = "UPDATE clientes SET saldo = saldo - ? WHERE pin = ?";
        String sqlCredito = "UPDATE clientes SET saldo = saldo + ? WHERE pin = ?";
        try {
            conexion.setAutoCommit(false);
            try (PreparedStatement ps = conexion.prepareStatement(sqlDebito)) {
                ps.setDouble(1, monto);
                ps.setString(2, pinOrigen);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conexion.prepareStatement(sqlCredito)) {
                ps.setDouble(1, monto);
                ps.setString(2, pinDestino);
                ps.executeUpdate();
            }
            conexion.commit();
            System.out.println("[ClienteDAO] Transferencia atómica completada.");
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error en transferencia, haciendo rollback: " + e.getMessage());
            try {
                conexion.rollback();
            } catch (SQLException ex) {
                System.err.println("[ClienteDAO] Error en rollback: " + ex.getMessage());
            }
        } finally {
            try {
                conexion.setAutoCommit(true);
            } catch (SQLException e) {
                System.err.println("[ClienteDAO] Error al restaurar autoCommit: " + e.getMessage());
            }
        }
    }

    /**
     * Crea una cuenta nueva usando el procedimiento almacenado {@code insertar_cliente}.
     * El número de cuenta es generado aleatoriamente y verificado como único.
     *
     * @param nombre nombre del titular
     * @param pin    PIN cifrado con SHA-256
     * @return número de cuenta de 7 dígitos asignado, o {@code null} si hubo error
     */
    @Override
    public String crear(String nombre, String pin) {
        String sqlInsert = "INSERT INTO clientes (numero_cuenta, pin, nombre, saldo) " +
                "VALUES (generar_numero_cuenta(), ?, ?, 0.00)";
        String sqlBuscar = "SELECT numero_cuenta FROM clientes WHERE pin = ?";
        try {
            try (PreparedStatement ps = conexion.prepareStatement(sqlInsert)) {
                ps.setString(1, pin);
                ps.setString(2, nombre);
                ps.execute();
            }
            try (PreparedStatement ps = conexion.prepareStatement(sqlBuscar)) {
                ps.setString(1, pin);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) return rs.getString("numero_cuenta");
            }
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al crear cliente: " + e.getMessage());
        }
        return null;
    }

    /**
     * Busca un cliente por nombre exacto.
     *
     * @param nombre nombre del titular
     * @return {@code Optional} con el cliente, o vacío si no existe
     */
    @Override
    public Optional<ModeloCliente> buscarPorNombre(String nombre) {
        String sql = "SELECT * FROM clientes WHERE nombre = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapear(rs));
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al buscar por nombre: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Autentica un cliente verificando número de cuenta y PIN simultáneamente.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @param pinCifrado   PIN cifrado con SHA-256
     * @return {@code Optional} con el cliente si las credenciales son correctas
     */
    @Override
    public Optional<ModeloCliente> buscarPorNumeroCuenta(String numeroCuenta, String pinCifrado) {
        String sql = "SELECT * FROM clientes WHERE numero_cuenta = ? AND pin = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, numeroCuenta);
            ps.setString(2, pinCifrado);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapear(rs));
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al buscar por número de cuenta: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Busca un cliente solo por número de cuenta, sin verificar PIN.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @return {@code Optional} con el cliente, o vacío si no existe
     */
    @Override
    public Optional<ModeloCliente> buscarPorNumeroCuenta(String numeroCuenta) {
        String sql = "SELECT * FROM clientes WHERE numero_cuenta = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, numeroCuenta);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Optional.of(mapear(rs));
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al buscar por número de cuenta: " + e.getMessage());
        }
        return Optional.empty();
    }

    /**
     * Mapea un {@link ResultSet} a un objeto {@link ModeloCliente}.
     *
     * @param rs resultado de la consulta posicionado en una fila
     * @return instancia de {@link ModeloCliente}
     * @throws SQLException si ocurre un error al leer el ResultSet
     */
    private ModeloCliente mapear(ResultSet rs) throws SQLException {
        return new ModeloCliente(
                rs.getInt("id"),
                rs.getString("numero_cuenta"),
                rs.getString("pin"),
                rs.getString("nombre"),
                rs.getDouble("saldo"));
    }

    /**
     * Actualiza el PIN de un cliente identificado por su número de cuenta.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @param nuevoPin     nuevo PIN cifrado con SHA-256
     * @return {@code true} si se actualizó correctamente
     */
    @Override
    public boolean actualizarPin(String numeroCuenta, String nuevoPin) {
        String sql = "UPDATE clientes SET pin = ? WHERE numero_cuenta = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nuevoPin);
            ps.setString(2, numeroCuenta);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("[ClienteDAO] Error al actualizar PIN: " + e.getMessage());
            return false;
        }
    }
}