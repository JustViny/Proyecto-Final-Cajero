package org.example.proyecto_final_cajero.Model.DAO;

public interface SesionDAO {
    int iniciarSesion();
    void cerrarSesion(int sesionId);
    void registrarIntentoFallido(int sesionId);
}