package org.example.proyecto_final_cajero.Model.Strategy;

import org.example.proyecto_final_cajero.Model.ModeloCliente;

public interface StrategyTransaccion {
    void ejecutar(ModeloCliente cliente);
}