package ar.edu.unlu.thegame.modelo;

public interface ObservableJuego {
    void agregarObservador(ObservadorJuego observador);
    void quitarObservador(ObservadorJuego observador);
    void notificar(EventoJuego evento);
}
