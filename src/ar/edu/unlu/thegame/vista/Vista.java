package ar.edu.unlu.thegame.vista;

import ar.edu.unlu.thegame.controlador.ControladorTheGame;

public interface Vista {
    void setControlador(ControladorTheGame controlador);
    void iniciar();
    void mostrarEstado();
    void mostrarError(String mensaje);
    void mostrarVictoria();
    void mostrarDerrota();
    void mostrarSalaDeEspera();
    void mostrarMensaje(String mensaje);
}
