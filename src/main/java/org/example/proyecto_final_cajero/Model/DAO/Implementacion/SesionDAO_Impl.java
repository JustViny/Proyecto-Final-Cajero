package org.example.proyecto_final_cajero.Model.DAO.Implementacion;

import org.example.proyecto_final_cajero.Model.DAO.SesionDAO;
import org.example.proyecto_final_cajero.Model.DAO.Util.Posgres_Conexion;

import java.sql.*;

/**
 * aqui se implemeta lo de la clase SesionDAO - registro de sesiones
 */

public class SesionDAO_Impl implements SesionDAO {

    private final Connection conexion;

    public SesionDAO_Impl() {
        this.conexion = Posgres_Conexion.getInstancia().getConexion();
    }

    @Override
    public int iniciarSesion() {
        String sql = "INSERT INTO sesiones (fecha_inicio) VALUES (CURRENT_TIMESTAMP) RETURNING id";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
        return -1;
    }

    @Override
    public void cerrarSesion(int sesionId) {
        String sql = "UPDATE sesiones SET fecha_cierre = CURRENT_TIMESTAMP WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, sesionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    @Override
    public void registrarIntentoFallido(int sesionId) {
        String sql = "UPDATE sesiones SET intentos_fallidos = intentos_fallidos + 1 WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, sesionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }

    /**
     * Asocia el cliente autenticado a la sesión activa.
     *
     * @param sesionId  id de la sesión activa
     * @param clienteId id del cliente autenticado
     */
    @Override
    public void asociarCliente(int sesionId, int clienteId) {
        String sql = "UPDATE sesiones SET cliente_id = ? WHERE id = ?";
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, clienteId);
            ps.setInt(2, sesionId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println(e.getMessage());
        }
    }
}