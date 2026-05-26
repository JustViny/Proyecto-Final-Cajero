package org.example.proyecto_final_cajero.Model.DAO.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Conecta el codigo con PostgreSQL
 */

public class Posgres_Conexion {

    private static Posgres_Conexion instancia;
    private Connection conexion;

    private static final String URL      = "jdbc:postgresql://localhost:5432/cajero";
    private static final String USUARIO  = "postgres";
    private static final String PASSWORD = "1234";

    private Posgres_Conexion() {
        try {
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Error al conectar: " + e.getMessage());
        }
    }

    /**
     * instancia única.
     */
    public static Posgres_Conexion getInstancia() {
        if (instancia == null) {
            instancia = new Posgres_Conexion();
        }
        return instancia;
    }

    /**
     * conexión activa.
     */
    public Connection getConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("Error al reconectar: " + e.getMessage());
        }
        return conexion;
    }
}