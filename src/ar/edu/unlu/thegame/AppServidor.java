package ar.edu.unlu.thegame;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.Util;
import ar.edu.unlu.rmimvc.servidor.Servidor;
import ar.edu.unlu.thegame.modelo.JuegoTheGame;

import javax.swing.JOptionPane;
import java.rmi.RemoteException;
import java.util.ArrayList;

public class AppServidor {

    public static void main(String[] args) {
        ArrayList<String> ips = Util.getIpDisponibles();
        String ip = (String) JOptionPane.showInputDialog(
                null,
                "Elegí la IP en la que va a escuchar el servidor",
                "The Game - Servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                ips.toArray(),
                null);
        if (ip == null) {
            return;
        }

        String puertoTexto = (String) JOptionPane.showInputDialog(
                null,
                "Puerto del servidor",
                "The Game - Servidor",
                JOptionPane.QUESTION_MESSAGE,
                null,
                null,
                8888);
        if (puertoTexto == null) {
            return;
        }
        int puerto = Integer.parseInt(puertoTexto);

        JuegoTheGame juego = new JuegoTheGame();

        Servidor servidor = new Servidor(ip, puerto);
        try {
            servidor.iniciar(juego);
        } catch (RemoteException | RMIMVCException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "No se pudo iniciar el servidor.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
