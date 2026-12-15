package ar.edu.unlu.thegame;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.vista.VistaConsolaFX;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.Optional;

public class AppCliente extends Application {

    private static final String IP = "127.0.0.1";
    private static final String IP_SERVIDOR = "127.0.0.1";
    private static final int PUERTO_SERVIDOR = 8888;

    @Override
    public void start(Stage stage) {
        TextInputDialog dialogo = new TextInputDialog("9001");
        dialogo.setTitle("The Game");
        dialogo.setHeaderText("Puerto de este cliente (uno distinto para cada jugador)");
        Optional<String> respuesta = dialogo.showAndWait();
        if (respuesta.isEmpty()) {
            Platform.exit();
            return;
        }
        int puerto = Integer.parseInt(respuesta.get());

        VistaConsolaFX vista = new VistaConsolaFX();
        ControladorTheGame controlador = new ControladorTheGame(vista);

        Cliente cliente = new Cliente(IP, puerto, IP_SERVIDOR, PUERTO_SERVIDOR);
        try {
            cliente.iniciar(controlador);
        } catch (RemoteException | RMIMVCException e) {
            e.printStackTrace();
            Alert alerta = new Alert(Alert.AlertType.ERROR, "No se pudo conectar al servidor.");
            alerta.showAndWait();
            Platform.exit();
            return;
        }
        controlador.iniciar();
    }

     public static void main(String[] args) {
        launch(args);
     }
}
