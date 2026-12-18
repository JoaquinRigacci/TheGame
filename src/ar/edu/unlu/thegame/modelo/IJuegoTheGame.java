package ar.edu.unlu.thegame.modelo;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;

import java.rmi.RemoteException;
import java.util.List;

public interface IJuegoTheGame extends IObservableRemoto {
    void agregarJugador(String nombre) throws RemoteException;
    void quitarJugador(String nombre) throws RemoteException;
    void iniciarPartida() throws RemoteException;
    void jugarCarta(String nombre, int posicion, TipoPila tipo) throws RemoteException;
    void terminarTurno(String nombre) throws RemoteException;
    boolean estaEnCurso() throws RemoteException;
    String getNombreJugadorActual() throws RemoteException;
    List<String> getNombresJugadores() throws RemoteException;
    List<Carta> getManoDe(String nombre) throws RemoteException;
    int getCantidadCartasDe(String nombre) throws RemoteException;
    boolean esTurnoDe(String nombre) throws RemoteException;
    boolean estaVaciaLaPila(TipoPila tipo) throws RemoteException;
    Carta getTopePila(TipoPila tipo) throws RemoteException;
    int cantidadCartasMazo() throws RemoteException;
    int getTurnosJugados() throws RemoteException;
    int getPuntaje() throws RemoteException;
    List<ResultadoPartida> getRanking() throws RemoteException;
    void guardarPartida() throws RemoteException;
    void cargarPartida() throws RemoteException;
}
