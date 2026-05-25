package org.example.proyecto_final_cajero.Model.Singleton;

import org.example.proyecto_final_cajero.Model.DAO.*;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.*;
import org.example.proyecto_final_cajero.Model.ModeloCliente;

/**
 * Patron singleton - sesión del cliente
 */
public class SesionUsuario {
    private static SesionUsuario instancia;
    private ModeloCliente clienteActual;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private final SesionDAO sesionDAO;
    private int sesionId = -1;

    private SesionUsuario() {
        clienteDAO = new ClienteDAO_Impl();
        transaccionDAO = new TransaccionDAO_Impl();
        sesionDAO = new SesionDAO_Impl();
        sesionId = sesionDAO.iniciarSesion();
    }

    /**
     * instancia única.
     */
    public static SesionUsuario getInstancia() {
        if (instancia == null) instancia = new SesionUsuario();
        return instancia;
    }

    /**
     * Validacion de PIN encriptado e inicia sesión.
     * cierra sesion
     */
    public boolean login(String pin) {
        ModeloCliente encontrado = clienteDAO.buscarPorId(pin);
        if (encontrado != null) {
            clienteActual = encontrado;
            return true;
        }
        sesionDAO.registrarIntentoFallido(sesionId);
        return false;
    }

    public void cerrarSesion() {
        sesionDAO.cerrarSesion(sesionId);
        clienteActual = null;
        instancia = null;
    }

    public ModeloCliente getClienteActual() { return clienteActual; }
    public ClienteDAO getClienteDAO() { return clienteDAO; }
    public TransaccionDAO getTransaccionDAO() { return transaccionDAO; }
    public SesionDAO getSesionDAO() { return sesionDAO; }
}