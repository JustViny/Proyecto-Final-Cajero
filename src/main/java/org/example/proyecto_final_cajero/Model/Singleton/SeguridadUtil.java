package org.example.proyecto_final_cajero.Model.Singleton;


import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Clase para encriptar contraseñas.
 * Se utiliza el patrón Singleton.
 */
public class SeguridadUtil {
    private static SeguridadUtil instancia;

    private SeguridadUtil() {}

    /**
     * Unica instancia de la clase.
     * @return Instancia de SeguridadUtil.
     */
    public static SeguridadUtil getInstancia() {
        if (instancia == null) {
            instancia = new SeguridadUtil();
        }
        return instancia;
    }

    /**
     * Encripta una cadena utilizando el algoritmo SHA-256.
     * @param texto Cadena original.
     * @return Cadena encriptada en formato hexadecimal.
     */
    public String encriptarSHA(String texto) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(texto.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Error al encriptar: " + e.getMessage());
        }
    }
}