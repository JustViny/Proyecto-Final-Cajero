package org.example.proyecto_final_cajero.Model.Singleton;


import org.example.proyecto_final_cajero.Model.DAO.AdminDAO;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.AdminDAO_Impl;
import org.example.proyecto_final_cajero.Model.ModeloAdmin;

/**
 * Patron Singleton - sesión del administrador
 */
public class SesionAdmin {
    private static SesionAdmin instancia;
    private final AdminDAO adminDAO;
    private ModeloAdmin adminActual;

    private SesionAdmin() {
        adminDAO = new AdminDAO_Impl();
    }

    /**
     * Instancia única.
     */
    public static SesionAdmin getInstancia() {
        if (instancia == null) instancia = new SesionAdmin();
        return instancia;
    }

    /**
     * Valida credenciales e inicia sesión.
     * cierra sesion
     */
    public boolean login(String usuario, String password) {
        ModeloAdmin encontrado = adminDAO.buscarPorCredenciales(usuario, password);
        if (encontrado != null) {
            adminActual = encontrado;
            return true;
        }
        return false;
    }

    public ModeloAdmin getAdminActual() { return adminActual; }
    public AdminDAO getAdminDAO() { return adminDAO; }

    public void cerrarSesion() {
        adminActual = null;
        instancia = null;
    }
}