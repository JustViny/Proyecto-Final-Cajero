package org.example.proyecto_final_cajero.Model;

/**
 * Representa un cliente del banco con su número de cuenta,
 * PIN cifrado, nombre y saldo disponible.
 *
 * <p>El número de cuenta es un identificador público de 7 dígitos
 * generado automáticamente por la base de datos. El PIN se almacena
 * cifrado con SHA-256 y nunca en texto plano.</p>
 */
public class ModeloCliente {

    /**
     * ID interno de la base de datos.
     */
    private int id;

    /**
     * Número de cuenta público de 7 dígitos (ej: "4823901").
     */
    private String numeroCuenta;

    /**
     * PIN cifrado con SHA-256.
     */
    private String pin;

    /**
     * Nombre completo del titular.
     */
    private String nombre;

    /**
     * Saldo disponible en la cuenta.
     */
    private double saldo;

    /**
     * Constructor completo — usado al recuperar clientes desde la BD.
     *
     * @param id           ID interno de la base de datos
     * @param numeroCuenta número de cuenta público de 7 dígitos
     * @param pin          PIN cifrado con SHA-256
     * @param nombre       nombre completo del titular
     * @param saldo        saldo disponible
     */
    public ModeloCliente(int id, String numeroCuenta, String pin, String nombre, double saldo) {
        this.id = id;
        this.numeroCuenta = numeroCuenta;
        this.pin = pin;
        this.nombre = nombre;
        this.saldo = saldo;
    }

    public int getId() {
        return id;
    }

    public String getNumeroCuenta() {
        return numeroCuenta;
    }

    public String getPin() {
        return pin;
    }

    public String getNombre() {
        return nombre;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setNumeroCuenta(String nc) {
        this.numeroCuenta = nc;
    }

    public void setPin(String pin) {
        this.pin = pin;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }
}