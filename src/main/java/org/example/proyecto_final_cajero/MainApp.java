package org.example.proyecto_final_cajero;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 *
 */
public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        FXMLLoader loader = new FXMLLoader(
                MainApp.class.getResource("login-view.fxml")
        );
        Scene scene = new Scene(loader.load(),800,600);
        scene.getStylesheets().add(
                MainApp.class.getResource("styles.css").toExternalForm()
        );
        stage.setTitle("Cajero Automático");
        stage.setResizable(false);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}