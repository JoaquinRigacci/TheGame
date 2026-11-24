package ar.edu.unlu.thegame.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Mazo {

    // Atributo
    private final List<Carta> cartas;

    // Constructor
    public Mazo() {
        this.cartas = new ArrayList<>();
        for (Color color : Color.values()) {
            for (int numero = 1; numero <= 10; numero++) {
                this.cartas.add(new Carta(numero, color));
            }
        }
        Collections.shuffle(this.cartas);
    }

    // Métodos
    public Carta robar() {
        if (this.estaVacio()) {
            throw new IllegalStateException("No se puede robar, el mazo está vacío.");
        }
        return this.cartas.removeLast();
    }

    public boolean estaVacio() {
        return this.cartas.isEmpty();
    }

    public int cantidadCartas() {
        return this.cartas.size();
    }

    public static interface ObservableJuego {
        void agregarObservador(ObservadorJuego observador);
        void quitarObservador(ObservadorJuego observador);
        void notificar(EventoJuego evento);
    }
}