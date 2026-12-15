package ar.edu.unlu.thegame.vista;

import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.modelo.Carta;
import ar.edu.unlu.thegame.modelo.TipoPila;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.List;
import ar.edu.unlu.thegame.modelo.Color;

public class VistaGrafica implements Vista {

    // Constantes
    private static final Border BORDE_NORMAL = BorderFactory.createLineBorder(java.awt.Color.GRAY, 1);
    private static final Border BORDE_SELECCIONADO = BorderFactory.createLineBorder(java.awt.Color.BLACK, 4);
    private static final int SIN_SELECCION = -1;

    // Atributos
    private final JFrame frame;
    private final JLabel lblEstado;
    private final JPanel panelMesa;
    private final JPanel panelMano;
    private final JButton btnTerminar;
    private ControladorTheGame controlador;
    private int cartaSeleccionada = SIN_SELECCION;
    private JButton botonSeleccionado;

    // Constructor
    public VistaGrafica() {
        this.frame = new JFrame("The Game");
        this.frame.setSize(800, 500);
        this.frame.setLayout(new BorderLayout());
        this.frame.setLocationRelativeTo(null);

        this.lblEstado = new JLabel("Bienvenido a The Game", SwingConstants.CENTER);
        this.panelMesa = new JPanel(new FlowLayout(FlowLayout.CENTER, 40, 40));
        this.panelMano = new JPanel(new FlowLayout());
        this.btnTerminar = new JButton("Terminar turno");
        this.btnTerminar.setEnabled(false);
        this.btnTerminar.addActionListener(e -> this.controlador.terminarTurno());

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.add(this.panelMano, BorderLayout.CENTER);
        JPanel panelBoton = new JPanel(new FlowLayout());
        panelBoton.add(this.btnTerminar);
        panelInferior.add(panelBoton, BorderLayout.EAST);

        this.frame.add(this.lblEstado, BorderLayout.NORTH);
        this.frame.add(this.panelMesa, BorderLayout.CENTER);
        this.frame.add(panelInferior, BorderLayout.SOUTH);

        this.frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controlador.salir();
            }
        });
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
        SwingUtilities.invokeLater(() -> {
            this.frame.setVisible(true);
            this.pedirNombre();
        });
    }

    @Override
    public void mostrarEstado() {
        if (this.controlador.getNombreJugador() == null) {
            SwingUtilities.invokeLater(() -> this.lblEstado.setText("La partida empezó sin vos."));
            return;
        }

        String jugadorActual = this.controlador.getNombreJugadorActual();
        int cartasMazo = this.controlador.cantidadCartasMazo();
        boolean miTurno = this.controlador.esMiTurno();
        List<Carta> mano = this.controlador.getMiMano();
        Carta topeAsc = this.topeDe(TipoPila.ASCENDENTE);
        Carta topeDesc = this.topeDe(TipoPila.DESCENDENTE);

        SwingUtilities.invokeLater(() -> {
            String turno = miTurno ? "Es TU turno" : "Turno de: " + jugadorActual;
            this.lblEstado.setText(turno + "  ·  Cartas en el mazo: " + cartasMazo);

            this.panelMesa.removeAll();
            this.panelMesa.add(this.crearBotonPila(TipoPila.ASCENDENTE, topeAsc, "1"));
            this.panelMesa.add(this.crearBotonPila(TipoPila.DESCENDENTE, topeDesc, "10"));

            this.panelMano.removeAll();
            this.cartaSeleccionada = SIN_SELECCION;
            this.botonSeleccionado = null;
            for (int i = 0; i < mano.size(); i++) {
                Carta carta = mano.get(i);
                int posicion = i;
                JButton boton = this.crearBotonCarta(carta, String.valueOf(carta.getNumero()));
                boton.addActionListener(e -> this.seleccionarCarta(posicion, boton));
                this.panelMano.add(boton);
            }

            this.btnTerminar.setEnabled(miTurno);

            this.frame.revalidate();
            this.frame.repaint();
        });
    }

    @Override
    public void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this.frame, mensaje, "Error", JOptionPane.ERROR_MESSAGE));
    }

    @Override
    public void mostrarVictoria() {
        SwingUtilities.invokeLater(() -> {
            this.lblEstado.setText("Partida terminada · ¡GANARON!");
            this.btnTerminar.setEnabled(false);
            JOptionPane.showMessageDialog(this.frame, "¡GANARON! Jugaron todas las cartas del mazo.",
                    "Victoria", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    @Override
    public void mostrarDerrota() {
        String jugadorActual = this.controlador.getNombreJugadorActual();
        SwingUtilities.invokeLater(() -> {
            this.lblEstado.setText("Partida terminada · Perdieron");
            this.btnTerminar.setEnabled(false);
            JOptionPane.showMessageDialog(this.frame,
                    "PERDIERON. " + jugadorActual + " no tiene ninguna carta que pueda jugar.",
                    "Derrota", JOptionPane.WARNING_MESSAGE);
        });
    }

    @Override
    public void mostrarSalaDeEspera() {
        List<String> jugadores = this.controlador.getNombresJugadores();
        SwingUtilities.invokeLater(() -> {
            this.lblEstado.setText("Sala de espera · Jugadores: " + String.join(", ", jugadores));

            this.panelMesa.removeAll();
            JButton btnIniciar = new JButton("Iniciar partida");
            btnIniciar.addActionListener(e -> this.controlador.iniciarPartida());
            this.panelMesa.add(btnIniciar);

            this.panelMesa.revalidate();
            this.panelMesa.repaint();
        });
    }

    // Métodos privados
    private void pedirNombre() {
        String nombre = JOptionPane.showInputDialog(this.frame, "Escribí tu nombre:", "The Game", JOptionPane.QUESTION_MESSAGE);
        if (nombre == null) {
            this.controlador.salir();
            return;
        }
        this.controlador.unirse(nombre.trim());
        if (this.controlador.getNombreJugador() == null) {
            SwingUtilities.invokeLater(this::pedirNombre);
        }
    }

    private java.awt.Color colorDePantalla(Color color) {
        return switch (color) {
            case ROJO -> new java.awt.Color(220, 50, 50);
            case AZUL -> new java.awt.Color(50, 100, 220);
            case VERDE -> new java.awt.Color(50, 160, 80);
            case AMARILLO -> new java.awt.Color(240, 200, 40);
            case BLANCO -> java.awt.Color.WHITE;
        };
    }

    private java.awt.Color colorDeTexto(Color color) {
        return switch (color) {
            case AMARILLO, BLANCO -> java.awt.Color.BLACK;
            default -> java.awt.Color.WHITE;
        };
    }

    private JButton crearBotonCarta(Carta carta, String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(this.colorDePantalla(carta.getColor()));
        boton.setForeground(this.colorDeTexto(carta.getColor()));
        boton.setOpaque(true);
        boton.setFont(new Font("Arial", Font.BOLD, 18));
        boton.setPreferredSize(new Dimension(70, 90));
        boton.setToolTipText(carta.getNumero() + " " + carta.getColor());
        boton.setBorder(BORDE_NORMAL);
        return boton;
    }

    private JButton crearBotonPila(TipoPila tipo, Carta tope, String base) {
        JButton boton;
        if (tope == null) {
            boton = new JButton(tipo + " [" + base + "]");
        } else {
            boton = this.crearBotonCarta(tope, tipo + ": " + tope.getNumero());
        }
        boton.setPreferredSize(new Dimension(220, 120));
        boton.addActionListener(e -> this.jugarEn(tipo));
        return boton;
    }

    private Carta topeDe(TipoPila tipo) {
        if (this.controlador.estaVaciaLaPila(tipo)) {
            return null;
        }
        return this.controlador.getTopePila(tipo);
    }

    private void seleccionarCarta(int posicion, JButton boton) {
        if (this.botonSeleccionado != null) {
            this.botonSeleccionado.setBorder(BORDE_NORMAL);
        }
        this.cartaSeleccionada = posicion;
        this.botonSeleccionado = boton;
        boton.setBorder(BORDE_SELECCIONADO);
    }

    private void jugarEn(TipoPila tipo) {
        if (this.cartaSeleccionada == SIN_SELECCION) {
            this.mostrarError("Primero elegí una carta de tu mano.");
            return;
        }
        this.controlador.jugarCarta(this.cartaSeleccionada + 1, tipo);
    }
}
