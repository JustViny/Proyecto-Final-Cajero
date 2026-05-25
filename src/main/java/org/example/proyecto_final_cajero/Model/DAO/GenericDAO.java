package org.example.proyecto_final_cajero.Model.DAO;


import java.util.List;

/**
 * PROGRAMACION GENERICA
 * @param <T>  Tipo de entidad.
 * @param <ID> Tipo del identificador.
 * Busca algo por su ID.
 * Obtiene una lista de todas los datos
 */
public interface GenericDAO<T, ID> {

    T buscarPorId(ID id);
    List<T> obtenerTodos();
}