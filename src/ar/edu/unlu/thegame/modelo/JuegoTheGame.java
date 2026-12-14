package ar.edu.unlu.thegame.modelo;

import java.util.*;

public class JuegoTheGame implements ObservableJuego {

    // Constantes
    public static final int MINIMO_JUGADORES = 2;
    public static final int MAXIMO_JUGADORES = 5;

    // Atributos
    private final Mazo mazo;
    private final Map<TipoPila, PilaDescarte> pilas;
    private final List<Jugador> jugadores;
    private final List<ObservadorJuego> observadores;
    private int indiceJugadorActual;
    private Turno turnoActual;
    private boolean partidaEnCurso;

    // Constructor
    public JuegoTheGame() {
        this.mazo = new Mazo();

        this.pilas = new EnumMap<>(TipoPila.class);
        for (TipoPila tipo : TipoPila.values()) {
            this.pilas.put(tipo, new PilaDescarte(tipo));
        }

        this.jugadores = new ArrayList<>();
        this.observadores = new ArrayList<>();
        this.indiceJugadorActual = 0;
        this.partidaEnCurso = false;
    }

    // Lógica del juego
    public void agregarJugador(String nombre) {
        if (this.partidaEnCurso) {
            throw new IllegalStateException("La partida ya empezó.");
        }
        if (this.jugadores.size() >= MAXIMO_JUGADORES) {
            throw new IllegalStateException("La partida ya completó la cantidad máxima de jugadores (" + MAXIMO_JUGADORES + ").");
        }
        if (this.existeJugador(nombre)) {
            throw new IllegalArgumentException("Ya hay un jugador con ese nombre.");
        }

        this.jugadores.add(new Jugador(nombre));
        this.notificar(EventoJuego.JUGADOR_UNIDO);
    }

    public void iniciarPartida() {
        if (this.partidaEnCurso) {
            throw new IllegalStateException("La partida ya está en curso.");
        }
        if (this.jugadores.size() < MINIMO_JUGADORES) {
            throw new IllegalStateException("Se necesitan al menos " + MINIMO_JUGADORES + " jugadores.");
        }
        for (Jugador jugador : this.jugadores) {
            this.reponerMano(jugador);
        }
        this.turnoActual = new Turno(this.jugadorActual());
        this.partidaEnCurso = true;
        this.notificar(EventoJuego.PARTIDA_INICIADA);
        if (this.esDerrota()) {
            this.terminarPartida(EventoJuego.DERROTA);
        }
    }

    public void jugarCarta(String nombre, int posicion, TipoPila tipo) {
        this.validarPartidaEnCurso();
        this.validarTurnoDe(nombre);
        this.turnoActual.jugarCarta(posicion, this.pila(tipo));
        this.notificar(EventoJuego.CARTA_JUGADA);
        if (this.esVictoria()) {
            this.terminarPartida(EventoJuego.VICTORIA);
        }
    }

    public void terminarTurno(String nombre) {
        this.validarPartidaEnCurso();
        this.validarTurnoDe(nombre);
        this.turnoActual.finalizar();
        this.reponerMano(this.turnoActual.getJugador());
        this.avanzarTurno();
        this.turnoActual = new Turno(this.jugadorActual());
        this.notificar(EventoJuego.CAMBIO_TURNO);
        if (this.esDerrota()) {
            this.terminarPartida(EventoJuego.DERROTA);
        }
    }

    public boolean estaEnCurso() {
        return this.partidaEnCurso;
    }


    // Observer
    @Override
    public void agregarObservador(ObservadorJuego observador) {
        if (observador == null) {
            throw new IllegalArgumentException("El observador no puede ser nulo.");
        }
        this.observadores.add(observador);
    }

    @Override
    public void quitarObservador(ObservadorJuego observador) {
        if (observador == null) {
            throw new IllegalArgumentException("El observador no puede ser nulo.");
        }
        this.observadores.remove(observador);
    }

    @Override
    public void notificar(EventoJuego evento) {
        if (evento == null) {
            throw new IllegalArgumentException("El evento no puede ser nulo.");
        }
        for (ObservadorJuego observador : this.observadores) {
            observador.actualizar(evento);
        }
    }


    // Getters para la vista
    public String getNombreJugadorActual() {
        return this.jugadorActual().getNombre();
    }

    public List<Carta> getManoJugadorActual() {
        return this.jugadorActual().getMano();
    }

    public boolean estaVaciaLaPila(TipoPila tipo) {
        return this.pila(tipo).estaVacia();
    }

    public Carta getTopePila(TipoPila tipo) {
        return this.pila(tipo).getTope();
    }

    public int cantidadCartasMazo() {
        return this.mazo.cantidadCartas();
    }

    public List<Carta> getManoDe(String nombre) {
        return this.buscarJugador(nombre).getMano();
    }

    public boolean esTurnoDe(String nombre) {
        return this.partidaEnCurso && this.turnoActual.getJugador() == this.buscarJugador(nombre);
    }

    public List<String> getNombresJugadores() {
        List<String> nombres = new ArrayList<>();
        for (Jugador jugador : this.jugadores) {
            nombres.add(jugador.getNombre());
        }
        return nombres;
    }

    // Métodos privados
    private Jugador jugadorActual() {
        return this.jugadores.get(this.indiceJugadorActual);
    }

    private PilaDescarte pila(TipoPila tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de pila no puede ser nulo.");
        }
        return this.pilas.get(tipo);
    }

    private void validarPartidaEnCurso() {
        if (!this.partidaEnCurso) {
            throw new IllegalStateException("La partida no está en curso.");
        }
    }

    private void reponerMano(Jugador jugador) {
        while (jugador.cantidadCartas() < Jugador.MAXIMO_CARTAS_EN_MANO && !this.mazo.estaVacio()) {
            jugador.recibirCarta(this.mazo.robar());
        }
    }

    private boolean puedeJugarEnAlgunaPila(Jugador jugador) {
        for (PilaDescarte pila : this.pilas.values()) {
            if (jugador.puedeJugarEn(pila)) {
                return true;
            }
        }
        return false;
    }

    private boolean esVictoria() {
        for (Jugador jugador : this.jugadores) {
            if (jugador.tieneCartas()) {
                return false;
            }
        }
        return this.mazo.estaVacio();
    }

    private boolean esDerrota() {
        return this.jugadorActual().tieneCartas() && !this.puedeJugarEnAlgunaPila(this.jugadorActual());
    }

    private void avanzarTurno() {
        do {
            this.indiceJugadorActual = (this.indiceJugadorActual + 1) % this.jugadores.size();
        } while (!this.jugadorActual().tieneCartas());
    }

    private void terminarPartida(EventoJuego evento) {
        this.partidaEnCurso = false;
        this.notificar(evento);
    }

    private Jugador buscarJugador(String nombre) {
        for (Jugador jugador : this.jugadores) {
            if (jugador.getNombre().equals(nombre)) {
                return jugador;
            }
        }
        throw new IllegalArgumentException("No existe ningún jugador con ese nombre.");
    }

    private boolean existeJugador(String nombre) {
        for (Jugador jugador : this.jugadores) {
            if (jugador.getNombre().equals(nombre)) {
                return true;
            }
        }
        return false;
    }

    private void validarTurnoDe(String nombre) {
        if (!this.esTurnoDe(nombre)) {
            throw new IllegalStateException("No es tu turno.");
        }
    }
}
