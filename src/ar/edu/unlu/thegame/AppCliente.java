package ar.edu.unlu.thegame;

import ar.edu.unlu.rmimvc.RMIMVCException;
import ar.edu.unlu.rmimvc.cliente.Cliente;
import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.vista.Vista;
import ar.edu.unlu.thegame.vista.VistaConsolaFX;
import ar.edu.unlu.thegame.vista.VistaGrafica;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.control.Alert;
import javafx.scene.control.TextInputDialog;
import javafx.stage.Stage;

import java.rmi.RemoteException;
import java.util.Optional;
import ar.edu.unlu.rmimvc.Util;
import javafx.scene.control.ChoiceDialog;
import java.util.List;

public class AppCliente extends Application {

    @Override
    public void start(Stage stage) {
        List<String> ips = Util.getIpDisponibles();
        ChoiceDialog<String> dialogoIp = new ChoiceDialog<>(ips.get(0), ips);
        dialogoIp.setTitle("The Game");
        dialogoIp.setHeaderText("IP de este cliente");
        Optional<String> ip = dialogoIp.showAndWait();
        if (ip.isEmpty()) {
            Platform.exit();
            return;
        }


        Optional<String> puerto = this.preguntar("Puerto de este cliente (uno distinto para cada jugador)", "9001");
        if (puerto.isEmpty()) {
            Platform.exit();
            return;
        }

        Optional<String> ipServidor = this.preguntar("IP del servidor", "127.0.0.1");
        if (ipServidor.isEmpty()) {
            Platform.exit();
            return;
        }

        Optional<String> puertoServidor = this.preguntar("Puerto del servidor", "8888");
        if (puertoServidor.isEmpty()) {
            Platform.exit();
            return;
        }

        ChoiceDialog<String> dialogoVista = new ChoiceDialog<>("Gráfica", "Gráfica", "Consola");
        dialogoVista.setTitle("The Game");
        dialogoVista.setHeaderText("¿Qué vista querés usar?");
        Optional<String> tipoVista = dialogoVista.showAndWait();
        if (tipoVista.isEmpty()) {
            Platform.exit();
            return;
        }

        Vista vista;
        if (tipoVista.get().equals("Consola")) {
            vista = new VistaConsolaFX();
        } else {
            vista = new VistaGrafica();
        }

        ControladorTheGame controlador = new ControladorTheGame(vista);

        Cliente cliente = new Cliente(ip.get(), Integer.parseInt(puerto.get()),
                ipServidor.get(), Integer.parseInt(puertoServidor.get()));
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

    private Optional<String> preguntar(String pregunta, String valorInicial) {
        TextInputDialog dialogo = new TextInputDialog(valorInicial);
        dialogo.setTitle("The Game");
        dialogo.setHeaderText(pregunta);
        return dialogo.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
