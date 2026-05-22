package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloCliente;

public interface ClienteDAO {
    ModeloCliente buscarPorPin(String pin);
    void actualizarSaldo(String pin, double nuevoSaldo);
}