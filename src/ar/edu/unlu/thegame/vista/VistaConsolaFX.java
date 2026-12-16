package ar.edu.unlu.thegame.vista;

import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.modelo.Carta;
import ar.edu.unlu.thegame.modelo.ResultadoPartida;
import ar.edu.unlu.thegame.modelo.TipoPila;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class VistaConsolaFX implements Vista {

    // Constante
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy  HH:mm");

    // Atributos
    private final Stage stage;
    private final TextArea salida;
    private final TextField entrada;
    private ControladorTheGame controlador;

    // Constructor
    public VistaConsolaFX() {
        this.salida = new TextArea();
        this.salida.setEditable(false);  // no se puede editar
        this.salida.setFont(Font.font("Consolas", 14));  // usa una fuente monoespaciada

        this.entrada = new TextField();
        this.entrada.setPromptText("Escribí un comando y apretá Enter");  // texto de ayuda

        BorderPane panel = new BorderPane();
        panel.setCenter(this.salida);
        panel.setBottom(this.entrada);

        this.stage = new Stage();
        this.stage.setScene(new Scene(panel, 700, 500));
        this.stage.setTitle("The Game - Consola");

        this.entrada.setOnAction(e -> this.procesarEntrada()); // e -> ... es una lambda: equivale a una clase anónima que implementa EventHandler
        this.stage.setOnCloseRequest(e -> this.controlador.salir());
    }

    @Override
    public void setControlador(ControladorTheGame controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador no puede ser nulo.");
        }
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        this.stage.show();
        this.escribir("THE GAME (Quick and Easy)");
        this.escribir("Escribí tu nombre para unirte a la partida:");
        this.escribir("Escribí 'ayuda' para ver los comandos.");
    }

    @Override
    public void mostrarEstado() {
        if (this.controlador.getNombreJugador() == null) {
            this.escribir("La partida empezó sin vos.");
            return;
        }
        this.escribir("");
        this.escribir("MESA");
        this.mostrarPila(TipoPila.ASCENDENTE, "1");
        this.mostrarPila(TipoPila.DESCENDENTE, "10");
        this.escribir("Cartas en el mazo: " + this.controlador.cantidadCartasMazo());
        this.escribir("Turno de: " + this.controlador.getNombreJugadorActual());
        this.escribir("Tu mano (" + this.controlador.getNombreJugador() + "):");
        List<Carta> mano = this.controlador.getMiMano();
        if (mano.isEmpty()) {
            this.escribir("  (sin cartas)");
        } else {
            for (int i = 0; i < mano.size(); i++) {
                this.escribir("  " + (i + 1) + ") " + this.formatearCarta(mano.get(i)));
            }
        }

        if (this.controlador.esMiTurno()) {
            this.escribir(">> Es tu turno. Jugá una o dos cartas y después escribí 'terminar'.");
        } else if (this.controlador.estaEnCurso()) {
            this.escribir("Esperá tu turno.");
        }
    }

    @Override
    public void mostrarError(String mensaje) {
        this.escribir("Error: " + mensaje);
    }

    @Override
    public void mostrarVictoria() {
        this.escribir("");
        this.escribir("¡GANARON! Jugaron todas las cartas del mazo.");
        this.mostrarPuntajeYRanking();
    }

    @Override
    public void mostrarDerrota() {
        this.escribir("");
        this.escribir("PERDIERON. " + this.controlador.getNombreJugadorActual() + " no tiene ninguna carta que pueda jugar.");
        this.mostrarPuntajeYRanking();
    }

    @Override
    public void mostrarSalaDeEspera() {
        this.escribir("Jugadores en sala: " + this.controlador.getNombresJugadores());
        this.escribir("Cuando estén todos, escribí 'iniciar' (o 'cargar' para continuar una partida guardada).");
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        this.escribir(mensaje);
    }

    // Métodos privados
    private void escribir(String linea) {
        Platform.runLater(() -> this.salida.appendText(linea + "\n"));
    }

    private void procesarEntrada() {
        String texto = this.entrada.getText().trim();
        this.entrada.clear();

        if (texto.isEmpty()) {
            return;
        }

        this.escribir("> " + texto);

        if (texto.equalsIgnoreCase("ayuda")) {
            this.mostrarAyuda();
            return;
        }

        if (this.controlador.getNombreJugador() == null) {
            this.controlador.unirse(texto);
        } else {
            this.procesarComando(texto);
        }
    }

    private void procesarComando(String texto) {
        String[] partes = texto.toLowerCase().split("\\s+");

        switch (partes[0]) {
            case "iniciar" -> this.controlador.iniciarPartida();
            case "jugar" -> this.procesarJugar(partes);
            case "terminar" -> this.controlador.terminarTurno();
            case "guardar" -> this.controlador.guardarPartida();
            case "cargar" -> this.controlador.cargarPartida();
            default -> this.mostrarError("Comando desconocido. Escribí 'ayuda' para ver los comandos.");
        }
    }

    private void procesarJugar(String[] partes) {
        if (partes.length != 3) {
            this.mostrarError("Uso: jugar <carta> <asc|desc>. Ejemplo: jugar 2 asc");
            return;
        }

        int numeroCarta;
        try {
            numeroCarta = Integer.parseInt(partes[1]);
        } catch (NumberFormatException e) {
            this.mostrarError("La carta tiene que ser un número.");
            return;
        }

        TipoPila tipo;
        switch (partes[2]) {
            case "asc" -> tipo = TipoPila.ASCENDENTE;
            case "desc" -> tipo = TipoPila.DESCENDENTE;
            default -> {
                this.mostrarError("La pila tiene que ser 'asc' o 'desc'.");
                return;
            }
        }

        this.controlador.jugarCarta(numeroCarta, tipo);
    }

    private void mostrarAyuda() {
        this.escribir("Comandos:");
        this.escribir("  iniciar              → empieza la partida (cuando estén todos)");
        this.escribir("  jugar <carta> <pila> → juega tu carta en la pila asc o desc. Ej: jugar 2 asc");
        this.escribir("  terminar             → termina tu turno");
        this.escribir("  guardar              → guarda la partida para continuarla después");
        this.escribir("  cargar               → continúa la partida guardada (desde la sala, con los mismos jugadores)");
        this.escribir("  ayuda                → muestra esta lista");
    }

    private String formatearCarta(Carta carta) {
        return carta.getNumero() + " " + carta.getColor();
    }

    private void mostrarPila(TipoPila tipo, String base) {
        if (this.controlador.estaVaciaLaPila(tipo)) {
            this.escribir(tipo + ": [" + base + "]");
        } else {
            this.escribir(tipo + ": " + this.formatearCarta(this.controlador.getTopePila(tipo)));
        }
    }

    private String formatearResultado(ResultadoPartida r) {
        String resultado = r.esVictoria() ? "Victoria" : r.getPuntaje() + " cartas sin jugar";
        return resultado + " · " + r.getTurnos() + " turnos · " + r.getJugadores()
                + " · " + r.getFecha().format(FORMATO_FECHA);
    }

    private void mostrarPuntajeYRanking() {
        this.escribir("Puntaje: " + this.controlador.getPuntaje() + " cartas sin jugar.");
        this.escribir("");
        this.escribir("TOP 5");

        List<ResultadoPartida> ranking = this.controlador.getRanking();
        if (ranking.isEmpty()) {
            this.escribir("  (todavía no hay partidas)");
            return;
        }
        for (int i = 0; i < ranking.size(); i++) {
            this.escribir("  " + (i + 1) + ") " + this.formatearResultado(ranking.get(i)));
        }
    }
}
