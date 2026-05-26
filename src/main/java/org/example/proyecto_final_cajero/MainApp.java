package org.example.proyecto_final_cajero;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.proyecto_final_cajero.Controller.Util.SceneManager;

/**
 *
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        SceneManager.cambiarEscena(stage,
                "/org/example/proyecto_final_cajero/login-view.fxml",
                "Cajero Automático", 800, 600);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}