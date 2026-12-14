package ar.edu.unlu.thegame.practica;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

public class HolaFX extends Application {

    @Override
    public void start(Stage stage) {
        BorderPane panel = new BorderPane();
        panel.setCenter(new Label("¡Hola! JavaFX funciona."));

        stage.setScene(new Scene(panel, 400, 200));
        stage.setTitle("Prueba JavaFX");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
