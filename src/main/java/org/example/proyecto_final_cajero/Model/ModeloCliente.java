package org.example.proyecto_final_cajero.Model;

/**
 * Clientes del banco
 */
public class ModeloCliente {
    private String pin;
    private String nombre;
    private double saldo;

    public ModeloCliente(String pin, String nombre, double saldo) {
        this.pin = pin;
        this.nombre = nombre;
        this.saldo = saldo;
    }

    public String getPin() { return pin; }
    public String getNombre() { return nombre; }
    public double getSaldo() { return saldo; }
    public void setPin(String pin) { this.pin = pin; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public void setSaldo(double saldo) { this.saldo = saldo; }
}