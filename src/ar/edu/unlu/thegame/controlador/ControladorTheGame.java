package ar.edu.unlu.thegame.controlador;

import ar.edu.unlu.thegame.modelo.*;
import ar.edu.unlu.thegame.vista.Vista;

import java.util.Collections;
import java.util.List;

public class ControladorTheGame implements ObservadorJuego {

    // Atributos
    private final JuegoTheGame juego;
    private final Vista vista;
    private String nombreJugador;

    // Constructor
    public ControladorTheGame(JuegoTheGame juego, Vista vista) {
        if (juego == null) {
            throw new IllegalArgumentException("El juego no puede ser nulo.");
        }
        if (vista == null) {
            throw new IllegalArgumentException("La vista no puede ser nula.");
        }
        this.juego = juego;
        this.vista = vista;
        this.juego.agregarObservador(this);
        this.vista.setControlador(this);
    }

    // Métodos
    public void iniciar() {
        this.vista.iniciar();
    }

    @Override
    public void actualizar(EventoJuego evento) {
        switch (evento) {
            case JUGADOR_UNIDO -> this.vista.mostrarSalaDeEspera();
            case PARTIDA_INICIADA, CARTA_JUGADA, CAMBIO_TURNO -> this.vista.mostrarEstado();
            case VICTORIA -> this.vista.mostrarVictoria();
            case DERROTA -> {
                this.vista.mostrarEstado();
                this.vista.mostrarDerrota();
            }
        }
    }

    public void jugarCarta(int numeroCarta, TipoPila tipo) {
        try {
            this.juego.jugarCarta(this.nombreJugador, numeroCarta - 1, tipo);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void terminarTurno() {
        try {
            this.juego.terminarTurno(this.nombreJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void unirse(String nombre) {
        try {
            this.juego.agregarJugador(nombre);
            this.nombreJugador = nombre;
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void iniciarPartida() {
        try {
            this.juego.iniciarPartida();
        } catch (IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }


    // Getters para la vista
    public String getNombreJugadorActual() {
        return this.juego.getNombreJugadorActual();
    }

    public List<Carta> getManoJugadorActual() {
        return this.juego.getManoJugadorActual();
    }

    public boolean estaVaciaLaPila(TipoPila tipo) {
        return this.juego.estaVaciaLaPila(tipo);
    }

    public Carta getTopePila(TipoPila tipo) {
        return this.juego.getTopePila(tipo);
    }

    public int cantidadCartasMazo() {
        return this.juego.cantidadCartasMazo();
    }

    public boolean estaEnCurso() {
        return this.juego.estaEnCurso();
    }

    public String getNombreJugador() {
        return this.nombreJugador;
    }

    public List<Carta> getMiMano() {
        return this.juego.getManoDe(this.nombreJugador);
    }

    public boolean esMiTurno() {
        return this.juego.esTurnoDe(this.nombreJugador);
    }

    public List<String> getNombresJugadores() {
        return this.juego.getNombresJugadores();
    }
}
