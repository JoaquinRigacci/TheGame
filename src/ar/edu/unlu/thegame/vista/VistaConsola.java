package ar.edu.unlu.thegame.vista;

import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.modelo.Carta;
import ar.edu.unlu.thegame.modelo.JuegoTheGame;
import ar.edu.unlu.thegame.modelo.TipoPila;

import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class VistaConsola implements Vista {

    // Atributos
    private ControladorTheGame controlador;
    private final Scanner scanner;

    // Constructor
    public VistaConsola() {
        this.scanner = new Scanner(System.in);
    }

    // Carga de nombres
    public List<String> pedirNombres() {
        System.out.println("THE GAME (Quick and Easy)");
        int cantidad = -1;
        while (cantidad < JuegoTheGame.MINIMO_JUGADORES || cantidad > JuegoTheGame.MAXIMO_JUGADORES) {
            System.out.println("¿Cuántos jugadores? (de 2 a 5)");
            cantidad = this.leerEntero();
        }

        List<String> nombres = new ArrayList<>();
        for (int i = 1; i <= cantidad; i++) {
            String nombre = "";
            while (nombre.isBlank()) {
                System.out.println("Nombre del jugador " + i + ":");
                nombre = this.scanner.nextLine().trim();
            }
            nombres.add(nombre);
        }
        return nombres;
    }

    // Métodos
    @Override
    public void setControlador(ControladorTheGame controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("El controlador no puede ser nulo.");
        }
        this.controlador = controlador;
    }

    @Override
    public void iniciar() {
        while (this.controlador.estaEnCurso()) {
            System.out.println("1. Jugar carta.");
            System.out.println("2. Terminar turno.");
            System.out.println("Elegí una opción:");
            int opcion = this.leerEntero();
            switch (opcion) {
                case 1 -> {
                    System.out.println("¿Qué carta querés jugar? (1 o 2)");
                    int numeroCarta = this.leerEntero();
                    TipoPila tipo = this.leerPila();
                    this.controlador.jugarCarta(numeroCarta, tipo);
                }
                case 2 -> this.controlador.terminarTurno();
                default -> this.mostrarError("Opción inválida.");
            }
        }
    }

    @Override
    public void mostrarEstado() {
        System.out.println();
        System.out.println("MESA");
        this.mostrarPila(TipoPila.ASCENDENTE, "1");
        this.mostrarPila(TipoPila.DESCENDENTE, "10");
        System.out.println("Cartas en el mazo: " + this.controlador.cantidadCartasMazo());

        System.out.println();
        System.out.println("Turno de: " + this.controlador.getNombreJugadorActual());
        List<Carta> mano = this.controlador.getManoJugadorActual();
        if (mano.isEmpty()) {
            System.out.println("(Sin cartas en la mano)");
        }
        for (int i = 0; i < mano.size(); i++) {
            System.out.println((i + 1) + ") " + this.formatearCarta(mano.get(i)));
        }
        System.out.println();
    }

    @Override
    public void mostrarError(String mensaje) {
        System.out.println("Error: " + mensaje);
    }

    @Override
    public void mostrarVictoria() {
        System.out.println();
        System.out.println("¡GANARON! Jugaron todas las cartas del mazo.");
    }

    @Override
    public void mostrarDerrota() {
        System.out.println();
        System.out.println("PERDIERON. " + this.controlador.getNombreJugadorActual()
                + " no tiene ninguna carta que pueda jugar.");
    }

    @Override
    public void mostrarSalaDeEspera() {
        System.out.println("Jugadores en la sala: " + this.controlador.getNombresJugadores());
    }


    // Métodos privados
    private int leerEntero() {
        String texto = this.scanner.nextLine().trim();
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private TipoPila leerPila() {
        TipoPila[] tipos = TipoPila.values();
        while (true) {
            System.out.println("¿En qué pila?");
            System.out.println("1. ASCENDENTE");
            System.out.println("2. DESCENDENTE");
            int opcion = this.leerEntero();
            if (opcion >= 1 && opcion <= tipos.length) {
                return tipos[opcion - 1];
            }
            this.mostrarError("Pila inválida. Elegí un número de la lista.");
        }
    }

    private void mostrarPila(TipoPila tipo, String base) {
        if (this.controlador.estaVaciaLaPila(tipo)) {
            System.out.println(tipo + ": [" + base + "]");
        } else {
            System.out.println(tipo + ": " + this.formatearCarta(this.controlador.getTopePila(tipo)));
        }
    }

    private String formatearCarta(Carta carta) {
        return carta.getNumero() + " " + carta.getColor();
    }
}
