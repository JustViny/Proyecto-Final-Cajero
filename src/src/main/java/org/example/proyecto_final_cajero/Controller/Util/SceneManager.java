package org.example.proyecto_final_cajero.Controller.Util;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Utilitario para la navegación entre vistas.
 *
 * <p>Centraliza la creación de escenas garantizando que el stylesheet
 * global se aplique siempre, sin importar desde qué controller se navegue.</p>
 */
public class SceneManager {

    private static final String CSS = "/org/example/proyecto_final_cajero/styles.css";

    /**
     * Carga un FXML, aplica el CSS global y lo muestra en el Stage dado.
     *
     * @param stage  ventana donde se mostrará la nueva escena
     * @param fxml   ruta absoluta del FXML (ej: "/org/example/.../menu-view.fxml")
     * @param titulo título de la ventana
     * @param ancho  ancho de la escena
     * @param alto   alto de la escena
     * @return el FXMLLoader cargado, para acceder al controller si se necesita
     * @throws Exception si el FXML no se encuentra o no se puede cargar
     */
    public static FXMLLoader cambiarEscena(Stage stage, String fxml,
                                           String titulo, double ancho, double alto)
            throws Exception {

        FXMLLoader loader = new FXMLLoader(SceneManager.class.getResource(fxml));
        Scene scene = new Scene(loader.load(), ancho, alto);
        scene.getStylesheets().add(SceneManager.class.getResource(CSS).toExternalForm());
        stage.setScene(scene);
        stage.setTitle(titulo);
        return loader;
    }
}