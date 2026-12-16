package ar.edu.unlu.thegame.modelo;

import java.io.Serializable;

public class Turno implements Serializable {

    // Constantes
    private static final long serialVersionUID = 1L;
    public static final int MINIMO_CARTAS_POR_TURNO = 1;
    public static final int MAXIMO_CARTAS_POR_TURNO = 2;

    // Atributos
    private final Jugador jugador;
    private int cartasJugadas;

    // Constructor
    public Turno(Jugador jugador) {
        if (jugador == null) {
            throw new IllegalArgumentException("El jugador no puede ser nulo.");
        }
        this.jugador = jugador;
        this.cartasJugadas = 0;
    }

    // Métodos
    public Jugador getJugador() {
        return this.jugador;
    }

    public void jugarCarta(int posicion, PilaDescarte pila) {
        if (this.cartasJugadas >= MAXIMO_CARTAS_POR_TURNO) {
            throw new IllegalStateException("Ya jugaste el máximo de cartas por turno.");
        }
        this.jugador.jugarCarta(posicion, pila);
        this.cartasJugadas++;
    }

    public void finalizar() {
        if (this.cartasJugadas < MINIMO_CARTAS_POR_TURNO) {
            throw new IllegalStateException("Tenés que jugar al menos una carta.");
        }
    }
}
