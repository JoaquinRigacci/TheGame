package ar.edu.unlu.thegame.modelo;

import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import ar.edu.unlu.thegame.servicios.Serializador;

import java.rmi.RemoteException;
import java.util.*;

public class JuegoTheGame extends ObservableRemoto implements IJuegoTheGame {

    // Constantes
    public static final int MINIMO_JUGADORES = 2;
    public static final int MAXIMO_JUGADORES = 5;
    private static final String ARCHIVO_PARTIDA = "partida.dat";

    // Atributos
    private Mazo mazo;
    private Map<TipoPila, PilaDescarte> pilas;
    private List<Jugador> jugadores;
    private int indiceJugadorActual;
    private Turno turnoActual;
    private int turnosJugados;
    private boolean partidaEnCurso;
    private final Ranking ranking;
    private final Serializador serializadorPartida;

    // Constructor
    public JuegoTheGame() {
        this.mazo = new Mazo();

        this.pilas = new EnumMap<>(TipoPila.class);
        for (TipoPila tipo : TipoPila.values()) {
            this.pilas.put(tipo, new PilaDescarte(tipo));
        }

        this.jugadores = new ArrayList<>();
        this.indiceJugadorActual = 0;
        this.partidaEnCurso = false;
        this.ranking = new Ranking();
        this.turnosJugados = 0;

        this.serializadorPartida = new Serializador(ARCHIVO_PARTIDA);
    }

    // Lógica del juego
    @Override
    public void agregarJugador(String nombre) throws RemoteException {
        if (this.partidaEnCurso || this.turnoActual != null) {
            throw new IllegalStateException("La partida ya empezó.");
        }
        if (this.jugadores.size() >= MAXIMO_JUGADORES) {
            throw new IllegalStateException("La partida ya completó la cantidad máxima de jugadores (" + MAXIMO_JUGADORES + ").");
        }
        if (this.existeJugador(nombre)) {
            throw new IllegalArgumentException("Ya hay un jugador con ese nombre.");
        }

        this.jugadores.add(new Jugador(nombre));
        this.notificarObservadores(EventoJuego.JUGADOR_UNIDO);
    }

    @Override
    public void quitarJugador(String nombre) throws RemoteException {
        if (this.partidaEnCurso || this.turnoActual != null) {
            throw new IllegalStateException("La partida ya empezó.");
        }
        this.jugadores.remove(this.buscarJugador(nombre));
        this.notificarObservadores(EventoJuego.JUGADOR_SALIO);
    }

    @Override
    public void iniciarPartida() throws RemoteException {
        if (this.partidaEnCurso) {
            throw new IllegalStateException("La partida ya está en curso.");
        }
        if (this.turnoActual != null) {
            throw new IllegalStateException("La partida ya terminó. Para jugar otra, reiniciá el servidor.");
        }
        if (this.jugadores.size() < MINIMO_JUGADORES) {
            throw new IllegalStateException("Se necesitan al menos " + MINIMO_JUGADORES + " jugadores.");
        }
        for (Jugador jugador : this.jugadores) {
            this.reponerMano(jugador);
        }
        this.turnoActual = new Turno(this.jugadorActual());
        this.turnosJugados = 1;
        this.partidaEnCurso = true;
        this.notificarObservadores(EventoJuego.PARTIDA_INICIADA);
        if (this.esDerrota()) {
            this.terminarPartida(EventoJuego.DERROTA);
        }
    }

    @Override
    public void jugarCarta(String nombre, int posicion, TipoPila tipo) throws RemoteException {
        this.validarPartidaEnCurso();
        this.validarTurnoDe(nombre);
        this.turnoActual.jugarCarta(posicion, this.pila(tipo));
        this.notificarObservadores(EventoJuego.CARTA_JUGADA);
        if (this.esVictoria()) {
            this.terminarPartida(EventoJuego.VICTORIA);
        }
    }

    @Override
    public void terminarTurno(String nombre) throws RemoteException {
        this.validarPartidaEnCurso();
        this.validarTurnoDe(nombre);
        this.turnoActual.finalizar();
        this.reponerMano(this.turnoActual.getJugador());
        this.avanzarTurno();
        this.turnoActual = new Turno(this.jugadorActual());
        this.turnosJugados++;
        this.notificarObservadores(EventoJuego.CAMBIO_TURNO);
        if (this.esDerrota()) {
            this.terminarPartida(EventoJuego.DERROTA);
        }
    }

    // Getters para la vista
    @Override
    public boolean estaEnCurso() throws RemoteException {
        return this.partidaEnCurso;
    }

    @Override
    public String getNombreJugadorActual() throws RemoteException {
        return this.jugadorActual().getNombre();
    }

    @Override
    public List<String> getNombresJugadores() throws RemoteException {
        List<String> nombres = new ArrayList<>();
        for (Jugador jugador : this.jugadores) {
            nombres.add(jugador.getNombre());
        }
        return nombres;
    }

    @Override
    public List<Carta> getManoDe(String nombre) throws RemoteException {
        return this.buscarJugador(nombre).getMano();
    }

    @Override
    public int getCantidadCartasDe(String nombre) throws RemoteException {
        return this.buscarJugador(nombre).cantidadCartas();
    }

    @Override
    public boolean esTurnoDe(String nombre) throws RemoteException {
        return this.partidaEnCurso && this.turnoActual.getJugador() == this.buscarJugador(nombre);
    }

    @Override
    public boolean estaVaciaLaPila(TipoPila tipo) throws RemoteException {
        return this.pila(tipo).estaVacia();
    }

    @Override
    public Carta getTopePila(TipoPila tipo) throws RemoteException {
        return this.pila(tipo).getTope();
    }

    @Override
    public int cantidadCartasMazo() throws RemoteException {
        return this.mazo.cantidadCartas();
    }

    @Override
    public int getTurnosJugados() throws RemoteException {
        return this.turnosJugados;
    }

    @Override
    public int getPuntaje() throws RemoteException {
        int total = this.mazo.cantidadCartas();
        for (Jugador jugador : this.jugadores) {
            total += jugador.cantidadCartas();
        }
        return total;
    }

    @Override
    public List<ResultadoPartida> getRanking() throws RemoteException {
        return this.ranking.getMejores();
    }


    // Persistencia
    @Override
    public void guardarPartida() throws RemoteException {
        this.validarPartidaEnCurso();
        EstadoPartida estado = new EstadoPartida(this.mazo, this.pilas, this.jugadores,
                this.indiceJugadorActual, this.turnoActual, this.turnosJugados);
        if (!this.serializadorPartida.writeOneObject(estado)) {
            throw new IllegalStateException("No se pudo guardar la partida.");
        }
    }

    @Override
    public void cargarPartida() throws RemoteException {
        if (this.partidaEnCurso) {
            throw new IllegalStateException("No se puede cargar una partida mientras hay otra en curso.");
        }
        EstadoPartida estado = (EstadoPartida) this.serializadorPartida.readFirstObject();
        if (estado == null) {
            throw new IllegalStateException("No hay ninguna partida guardada.");
        }
        if (!this.sonLosMismosJugadores(estado.getNombresJugadores())) {
            throw new IllegalStateException("Para continuar la partida guardada tienen que estar los mismos jugadores: "
                    + String.join(", ", estado.getNombresJugadores()) + ".");
        }
        this.mazo = estado.getMazo();
        this.pilas = estado.getPilas();
        this.jugadores = estado.getJugadores();
        this.indiceJugadorActual = estado.getIndiceJugadorActual();
        this.turnoActual = estado.getTurnoActual();
        this.turnosJugados = estado.getTurnosJugados();
        this.partidaEnCurso = true;
        this.notificarObservadores(EventoJuego.PARTIDA_INICIADA);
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

    private void terminarPartida(EventoJuego evento) throws RemoteException {
        this.partidaEnCurso = false;
        String nombres = String.join(", ", this.getNombresJugadores());
        this.ranking.agregar(new ResultadoPartida(nombres, this.getPuntaje(), this.turnosJugados));
        this.notificarObservadores(evento);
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

    private void validarTurnoDe(String nombre) throws RemoteException {
        if (!this.esTurnoDe(nombre)) {
            throw new IllegalStateException("No es tu turno.");
        }
    }

    private boolean sonLosMismosJugadores(List<String> nombresGuardados) throws RemoteException {
        return new HashSet<>(nombresGuardados).equals(new HashSet<>(this.getNombresJugadores()));
    }
}
