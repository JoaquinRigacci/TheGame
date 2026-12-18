package ar.edu.unlu.thegame.controlador;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.thegame.modelo.*;
import ar.edu.unlu.thegame.vista.Vista;

import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;

public class ControladorTheGame implements IControladorRemoto {

    // Atributos
    private IJuegoTheGame juego;
    private final Vista vista;
    private String nombreJugador;

    // Constructor
    public ControladorTheGame(Vista vista) {
        if (vista == null) {
            throw new IllegalArgumentException("La vista no puede ser nula.");
        }
        this.vista = vista;
        this.vista.setControlador(this);
    }

    // Métodos
    @Override
    public <T extends IObservableRemoto> void setModeloRemoto(T modeloRemoto) throws RemoteException {
        this.juego = (IJuegoTheGame) modeloRemoto;
    }

    public void iniciar() {
        this.vista.iniciar();
    }

    @Override
    public void actualizar(IObservableRemoto modelo, Object cambio) throws RemoteException {
        EventoJuego evento = (EventoJuego) cambio;
        switch (evento) {
            case JUGADOR_UNIDO, JUGADOR_SALIO -> this.vista.mostrarSalaDeEspera();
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
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
    }

    public void terminarTurno() {
        try {
            this.juego.terminarTurno(this.nombreJugador);
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
    }

    public void unirse(String nombre) {
        try {
            this.juego.agregarJugador(nombre);
            this.nombreJugador = nombre;
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
    }

    public void iniciarPartida() {
        try {
            this.juego.iniciarPartida();
        } catch (IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
    }

    public void guardarPartida() {
        try {
            this.juego.guardarPartida();
            this.vista.mostrarMensaje("Partida guardada.");
        } catch (IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
    }

    public void cargarPartida() {
        try {
            this.juego.cargarPartida();
        } catch (IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
    }

    public void salirDeLaSala() {
        try {
            if (this.nombreJugador != null) {
                this.juego.quitarJugador(this.nombreJugador);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            this.vista.mostrarError(e.getMessage());
            return;
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
        }
        this.salir();
    }

    public void salir() {
        try {
            this.juego.removerObservador(this);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        System.exit(0);
    }

    // Getters para la vista
    public String getNombreJugadorActual() {
        try {
            return this.juego.getNombreJugadorActual();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return "";
        }
    }

    public boolean estaVaciaLaPila(TipoPila tipo) {
        try {
            return this.juego.estaVaciaLaPila(tipo);
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return true;
        }
    }

    public Carta getTopePila(TipoPila tipo) {
        try {
            return this.juego.getTopePila(tipo);
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return null;
        }
    }

    public int cantidadCartasMazo() {
        try {
            return this.juego.cantidadCartasMazo();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return 0;
        }
    }

    public int getTurnosJugados() {
        try {
            return this.juego.getTurnosJugados();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return 0;
        }
    }

    public boolean estaEnCurso() {
        try {
            return this.juego.estaEnCurso();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return false;
        }
    }

    public String getNombreJugador() {
        return this.nombreJugador;
    }

    public List<Carta> getMiMano() {
        try {
            return this.juego.getManoDe(this.nombreJugador);
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return new ArrayList<>();
        }
    }

    public int getCantidadCartasDe(String nombre) {
        try {
            return this.juego.getCantidadCartasDe(nombre);
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return 0;
        }
    }

    public boolean esMiTurno() {
        try {
            return this.juego.esTurnoDe(this.nombreJugador);
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return false;
        }
    }

    public List<String> getNombresJugadores() {
        try {
            return this.juego.getNombresJugadores();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return new ArrayList<>();
        }
    }

    public int getPuntaje() {
        try {
            return this.juego.getPuntaje();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return 0;
        }
    }

    public List<ResultadoPartida> getRanking() {
        try {
            return this.juego.getRanking();
        } catch (RemoteException e) {
            this.manejarErrorDeRed(e);
            return new ArrayList<>();
        }
    }

    // Método privado
    private void manejarErrorDeRed(RemoteException e) {
        e.printStackTrace();
        this.vista.mostrarError("No se pudo comunicar con el servidor.");
    }
}
