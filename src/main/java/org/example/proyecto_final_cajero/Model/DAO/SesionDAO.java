package org.example.proyecto_final_cajero.Model.DAO;

/**
 * DAO para el registro y control de sesiones de usuario.
 *
 * <p>Permite rastrear cuándo inició y cerró sesión un cliente,
 * y cuántos intentos fallidos tuvo en cada sesión.</p>
 */
public interface SesionDAO {

    /**
     * Crea un nuevo registro de sesión en la base de datos.
     *
     * @return id de la sesión creada, o -1 si hubo error
     */
    int iniciarSesion();

    /**
     * Registra la fecha de cierre de la sesión activa.
     *
     * @param sesionId id de la sesión a cerrar
     */
    void cerrarSesion(int sesionId);

    /**
     * Incrementa en 1 el contador de intentos fallidos de la sesión.
     *
     * @param sesionId id de la sesión activa
     */
    void registrarIntentoFallido(int sesionId);

    /**
     * Asocia el cliente autenticado a la sesión activa.
     * Se llama justo después de un login exitoso.
     *
     * @param sesionId  id de la sesión activa
     * @param clienteId id del cliente autenticado
     */
    void asociarCliente(int sesionId, int clienteId);
}