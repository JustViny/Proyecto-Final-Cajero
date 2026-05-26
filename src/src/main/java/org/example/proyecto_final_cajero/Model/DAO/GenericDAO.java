package org.example.proyecto_final_cajero.Model.DAO;

import java.util.List;

/**
 * Interfaz genérica base para el patrón DAO (Data Access Object).
 *
 * <h2>Programación Genérica — Justificación</h2>
 *
 * <p>Esta interfaz aplica programación genérica mediante dos parámetros de tipo:</p>
 * <ul>
 *   <li>{@code <T>}  — el tipo de entidad que maneja el DAO
 *       (ej: {@code ModeloCliente}, {@code ModeloTransaccion}).</li>
 *   <li>{@code <ID>} — el tipo del identificador de esa entidad
 *       (ej: {@code String} para el PIN de un cliente, {@code Integer} para
 *       el ID de una transacción).</li>
 * </ul>
 *
 * <h2>Propósito</h2>
 * <p>Sin genéricos, cada DAO repetiría los mismos métodos ({@code buscarPorId},
 * {@code obtenerTodos}) con tipos distintos, violando el principio DRY
 * (Don't Repeat Yourself). Con esta interfaz genérica, todos los DAOs del
 * sistema comparten un contrato común y pueden extenderse con operaciones
 * específicas según la entidad:</p>
 *
 * <pre>
 *   GenericDAO&lt;ModeloCliente,     String&gt;  ← ClienteDAO
 *   GenericDAO&lt;ModeloTransaccion, Integer&gt; ← TransaccionDAO
 * </pre>
 *
 * <h2>Beneficios</h2>
 * <ul>
 *   <li>Reutilización: un solo contrato para todas las entidades.</li>
 *   <li>Seguridad de tipos en tiempo de compilación — no se puede pasar
 *       un {@code ModeloAdmin} donde se espera un {@code ModeloCliente}.</li>
 *   <li>Facilita agregar nuevas entidades sin duplicar código.</li>
 * </ul>
 *
 * @param <T>  tipo de la entidad gestionada por el DAO
 * @param <ID> tipo del identificador único de la entidad
 */
public interface GenericDAO<T, ID> {

    /**
     * Busca una entidad por su identificador único.
     *
     * @param id identificador de la entidad a buscar
     * @return la entidad encontrada, o {@code null} si no existe
     */
    T buscarPorId(ID id);

    /**
     * Obtiene la lista completa de entidades del tipo {@code T}.
     *
     * @return lista de entidades, o lista vacía si no hay ninguna
     */
    List<T> obtenerTodos();
}