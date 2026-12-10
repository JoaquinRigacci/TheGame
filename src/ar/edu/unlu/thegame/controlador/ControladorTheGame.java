package ar.edu.unlu.thegame.controlador;

import ar.edu.unlu.thegame.modelo.*;
import ar.edu.unlu.thegame.vista.Vista;

import java.util.List;

public class ControladorTheGame implements ObservadorJuego {

    // Atributos
    private final JuegoTheGame juego;
    private final Vista vista;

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
        this.juego.iniciarPartida();
        this.vista.iniciar();
    }

    @Override
    public void actualizar(EventoJuego evento) {
        switch (evento) {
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
            this.juego.jugarCarta(this.juego.getNombreJugadorActual(), numeroCarta - 1, tipo);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        }
    }

    public void terminarTurno() {
        try {
            this.juego.terminarTurno(this.juego.getNombreJugadorActual());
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
}
