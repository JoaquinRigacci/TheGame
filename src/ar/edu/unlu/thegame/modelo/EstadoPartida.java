package ar.edu.unlu.thegame.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class EstadoPartida implements Serializable {

    // Constante
    private static final long serialVersionUID = 1L;

    // Atributos
    private final Mazo mazo;
    private final Map<TipoPila, PilaDescarte> pilas;
    private final List<Jugador> jugadores;
    private final int indiceJugadorActual;
    private final Turno turnoActual;
    private final int turnosJugados;

    // Constructor
    EstadoPartida(Mazo mazo, Map<TipoPila, PilaDescarte> pilas, List<Jugador> jugadores, int indiceJugadorActual, Turno turnoActual, int turnosJugados) {
        this.mazo = mazo;
        this.pilas = pilas;
        this.jugadores = jugadores;
        this.indiceJugadorActual = indiceJugadorActual;
        this.turnoActual = turnoActual;
        this.turnosJugados = turnosJugados;
    }

    // Getters
    Mazo getMazo() {
        return this.mazo;
    }

    Map<TipoPila, PilaDescarte> getPilas() {
        return this.pilas;
    }

    List<Jugador> getJugadores() {
        return this.jugadores;
    }

    int getIndiceJugadorActual() {
        return this.indiceJugadorActual;
    }

    Turno getTurnoActual() {
        return this.turnoActual;
    }

    int getTurnosJugados() {
        return this.turnosJugados;
    }

    List<String> getNombresJugadores() {
        List<String> nombres = new ArrayList<>();
        for (Jugador jugador : this.jugadores) {
            nombres.add(jugador.getNombre());
        }
        return nombres;
    }
}
