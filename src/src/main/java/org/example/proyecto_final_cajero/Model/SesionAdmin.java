package org.example.proyecto_final_cajero.Model;

import org.example.proyecto_final_cajero.Model.DAO.AdminDAO;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.AdminDAO_Impl;
import org.example.proyecto_final_cajero.Model.Singleton.SeguridadUtil;

/**
 * Patrón Singleton — sesión activa del administrador.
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
     * Encripta la contraseña con SHA-256 antes de validar.
     */
    public boolean login(String usuario, String password) {
        String passwordEncriptado = SeguridadUtil.getInstancia().encriptarSHA(password);
        ModeloAdmin encontrado = adminDAO.buscarPorCredenciales(usuario, passwordEncriptado);
        if (encontrado != null) {
            adminActual = encontrado;
            return true;
        }
        return false;
    }

    public void cerrarSesion() {
        adminActual = null;
        instancia = null;
    }

    public ModeloAdmin getAdminActual() {
        return adminActual;
    }

    public AdminDAO getAdminDAO() {
        return adminDAO;
    }
}