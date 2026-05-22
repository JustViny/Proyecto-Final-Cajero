package org.example.proyecto_final_cajero.Model.DAO;

import org.example.proyecto_final_cajero.Model.ModeloTransaccion;
import java.util.List;

public interface TransaccionDAO {
    void registrar(String pin, String tipo, double monto);
    List<ModeloTransaccion> obtenerPorPin(String pin);
}