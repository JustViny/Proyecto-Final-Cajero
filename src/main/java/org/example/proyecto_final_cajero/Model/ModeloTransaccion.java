package org.example.proyecto_final_cajero.Model;

import java.time.LocalDateTime;

/**
 * Transacciones hechas por el cajero
 */
public class ModeloTransaccion {
    private int id;
    private String tipo;
    private double monto;
    private LocalDateTime fecha;

    public ModeloTransaccion(int id, String tipo, double monto, LocalDateTime fecha) {
        this.id = id;
        this.tipo = tipo;
        this.monto = monto;
        this.fecha = fecha;
    }

    public int getId() { return id; }
    public String getTipo() { return tipo; }
    public double getMonto() { return monto; }
    public LocalDateTime getFecha() { return fecha; }
}
