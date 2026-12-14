package ar.edu.unlu.thegame;


import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.modelo.JuegoTheGame;
import ar.edu.unlu.thegame.vista.VistaConsola;

import java.util.List;

public class TheGameMain {

    public static void main(String[] args) {
        VistaConsola vista = new VistaConsola();
        List<String> nombres = vista.pedirNombres();
        JuegoTheGame juego = new JuegoTheGame();
        for (String nombre : nombres) {
            juego.agregarJugador(nombre);
        }
        ControladorTheGame controlador = new ControladorTheGame(juego, vista);
        controlador.iniciar();
    }
}
