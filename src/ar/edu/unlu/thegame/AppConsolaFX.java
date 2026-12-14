package ar.edu.unlu.thegame;

import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.modelo.JuegoTheGame;
import ar.edu.unlu.thegame.vista.VistaConsolaFX;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.ChoiceDialog;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AppConsolaFX extends Application {

    @Override
    public void start(Stage stage) {
        List<Integer> opciones = new ArrayList<>();
        for (int i = JuegoTheGame.MINIMO_JUGADORES; i <= JuegoTheGame.MAXIMO_JUGADORES; i++) {
            opciones.add(i);
        }

        ChoiceDialog<Integer> dialogo = new ChoiceDialog<>(JuegoTheGame.MINIMO_JUGADORES, opciones);
        dialogo.setTitle("The Game");
        dialogo.setHeaderText("¿Cuántos jugadores van a jugar?");

        Optional<Integer> respuesta = dialogo.showAndWait();
        if (respuesta.isEmpty()) {
            Platform.exit();
            return;
        }

        int cantidad = respuesta.get();
        JuegoTheGame juego = new JuegoTheGame();
        for (int i = 0; i < cantidad; i++) {
            VistaConsolaFX vista = new VistaConsolaFX();
            ControladorTheGame controlador = new ControladorTheGame(juego, vista);
            controlador.iniciar();
        }
    }

     public static void main(String[] args) {
        launch(args);
     }
}
