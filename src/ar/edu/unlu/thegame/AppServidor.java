package ar.edu.unlu.thegame;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import ar.edu.unlu.thegame.modelo.JuegoTheGame;

import java.rmi.RemoteException;

public class AppServidor {

    private static final String IP = "127.0.0.1";
    private static final int PUERTO = 8888;

    public static void main(String[] args) {
        JuegoTheGame juego = new JuegoTheGame();

        Servidor servidor = new Servidor(IP, PUERTO);
        try {
            servidor.iniciar(juego);
        } catch (RemoteException | RMIMVCException e) {
            e.printStackTrace();
        }
    }
}
