package org.example.proyecto_final_cajero.Model.Singleton;

import org.example.proyecto_final_cajero.Model.DAO.*;
import org.example.proyecto_final_cajero.Model.DAO.Implementacion.*;
import org.example.proyecto_final_cajero.Model.ModeloCliente;

import java.util.Optional;

/**
 * Patrón Singleton — sesión activa del cliente autenticado.
 *
 * <p>Mantiene una única instancia durante toda la sesión del usuario,
 * almacenando el cliente activo y los DAOs necesarios para las operaciones.
 * La sesión se destruye al llamar a {@link #cerrarSesion()}.</p>
 */
public class SesionUsuario {

    private static SesionUsuario instancia;
    private ModeloCliente clienteActual;
    private final ClienteDAO clienteDAO;
    private final TransaccionDAO transaccionDAO;
    private final SesionDAO sesionDAO;
    private int sesionId;

    private SesionUsuario() {
        clienteDAO = new ClienteDAO_Impl();
        transaccionDAO = new TransaccionDAO_Impl();
        sesionDAO = new SesionDAO_Impl();
        sesionId = sesionDAO.iniciarSesion();
    }

    /**
     * Retorna la instancia única de la sesión activa.
     *
     * @return instancia de {@code SesionUsuario}
     */
    public static SesionUsuario getInstancia() {
        if (instancia == null) instancia = new SesionUsuario();
        return instancia;
    }

    /**
     * Autentica al cliente verificando número de cuenta y PIN cifrado.
     * Usa {@link Optional} para manejar el resultado sin retornos nulos.
     * Registra el cliente en la sesión activa si las credenciales son correctas.
     *
     * @param numeroCuenta número de cuenta de 7 dígitos
     * @param pinCifrado   PIN cifrado con SHA-256
     * @return {@code true} si las credenciales son correctas
     */
    public boolean login(String numeroCuenta, String pinCifrado) {
        Optional<ModeloCliente> encontrado =
                clienteDAO.buscarPorNumeroCuenta(numeroCuenta, pinCifrado);

        if (encontrado.isPresent()) {
            clienteActual = encontrado.get();
            sesionDAO.asociarCliente(sesionId, clienteActual.getId());
            return true;
        }

        sesionDAO.registrarIntentoFallido(sesionId);
        return false;
    }

    /**
     * Cierra la sesión activa, registra la fecha de cierre en la BD
     * y libera la instancia Singleton para permitir una nueva sesión.
     */
    public void cerrarSesion() {
        sesionDAO.cerrarSesion(sesionId);
        clienteActual = null;
        instancia = null;
    }

    public ModeloCliente getClienteActual() {
        return clienteActual;
    }

    public ClienteDAO getClienteDAO() {
        return clienteDAO;
    }

    public TransaccionDAO getTransaccionDAO() {
        return transaccionDAO;
    }

    public SesionDAO getSesionDAO() {
        return sesionDAO;
    }
}