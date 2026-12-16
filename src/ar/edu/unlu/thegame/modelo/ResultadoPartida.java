package ar.edu.unlu.thegame.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

public class ResultadoPartida implements Serializable {

    // Constante
    private static final long serialVersionUID = 2L;

    // Atributos
    private final String jugadores;
    private final int puntaje;
    private final int turnos;
    private final LocalDateTime fecha;

    // Constructor
    public ResultadoPartida(String jugadores, int puntaje, int turnos) {
        if (jugadores == null || jugadores.isBlank()) {
            throw new IllegalArgumentException("Los jugadores no pueden estar vacíos.");
        }
        if (puntaje < 0) {
            throw new IllegalArgumentException("El puntaje no puede ser negativo.");
        }
        if (turnos < 1) {
            throw new IllegalArgumentException("La partida tiene que haber durado al menos un turno.");
        }
        this.jugadores = jugadores;
        this.puntaje = puntaje;
        this.turnos = turnos;
        this.fecha = LocalDateTime.now();
    }

    // Getters
    public String getJugadores() {
        return this.jugadores;
    }

    public int getPuntaje() {
        return this.puntaje;
    }

    public int getTurnos() {
        return this.turnos;
    }

    public LocalDateTime getFecha() {
        return this.fecha;
    }

    // Método
    public boolean esVictoria() {
        return this.puntaje == 0;
    }
}
