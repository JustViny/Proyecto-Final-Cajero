package org.example.proyecto_final_cajero.Model.DAO.Util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class MySQL_Conexion {

    private static MySQL_Conexion instancia;
    private Connection conexion;

    private static final String URL      = "jdbc:postgresql://localhost:5432/cajero";
    private static final String USUARIO  = "postgres";
    private static final String PASSWORD = "1234";

    private MySQL_Conexion() {
        try {
            conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("Conexión exitosa a PostgreSQL.");
        } catch (SQLException e) {
            System.err.println("Error al conectar: " + e.getMessage());
        }
    }

    public static MySQL_Conexion getInstancia() {
        if (instancia == null) {
            instancia = new MySQL_Conexion();
        }
        return instancia;
    }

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

    public void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("Error al cerrar conexión: " + e.getMessage());
        }
    }
}