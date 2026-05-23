package org.example.proyecto_final_cajero.Model;

public class ModeloAdmin {
    private int id;
    private String usuario;
    private String nombre;

    public ModeloAdmin(int id, String usuario, String nombre) {
        this.id = id;
        this.usuario = usuario;
        this.nombre = nombre;
    }

    public int getId()        { return id; }
    public String getUsuario() { return usuario; }
    public String getNombre()  { return nombre; }
}