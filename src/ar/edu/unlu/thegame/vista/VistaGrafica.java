package ar.edu.unlu.thegame.vista;

import ar.edu.unlu.thegame.controlador.ControladorTheGame;
import ar.edu.unlu.thegame.modelo.Carta;
import ar.edu.unlu.thegame.modelo.Color;
import ar.edu.unlu.thegame.modelo.ResultadoPartida;
import ar.edu.unlu.thegame.modelo.TipoPila;

import javax.swing.*;
import javax.swing.border.Border;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontFormatException;
import java.awt.Graphics;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class VistaGrafica implements Vista {

    // Constantes
    private static final java.awt.Color COLOR_MAZO = new java.awt.Color(60, 60, 60);
    private static final java.awt.Color COLOR_MESA = new java.awt.Color(205, 170, 125);
    private static final java.awt.Color COLOR_CARTEL = new java.awt.Color(70, 45, 30);
    private static final java.awt.Color COLOR_TEXTO_CARTEL = new java.awt.Color(250, 240, 225);
    private static final java.awt.Color COLOR_PILA_VACIA = new java.awt.Color(235, 225, 205);
    private static final java.awt.Color COLOR_TURNO = new java.awt.Color(220, 50, 50);

    private static final Dimension TAMANIO_CARTA = new Dimension(150, 225);
    private static final Dimension TAMANIO_BOTON = new Dimension(220, 55);
    private static final int ANCHO_LATERAL = 300;
    private static final int ANCHO_LISTA_JUGADORES = 220;
    private static final Font FUENTE_BASE = cargarFuente();
    private static final Font FUENTE_CARTA = FUENTE_BASE.deriveFont(52f);

    private static final Border BORDE_NORMAL = BorderFactory.createLineBorder(java.awt.Color.GRAY, 1);
    private static final Border BORDE_SELECCIONADO = BorderFactory.createLineBorder(java.awt.Color.BLACK, 4);

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final int SIN_SELECCION = -1;


    // Atributos
    private final JFrame frame;
    private final JLabel lblEstado;
    private final JPanel panelMazo;
    private final JPanel panelMesa;
    private final JPanel panelJugadores;
    private final JPanel panelMano;
    private final JButton btnGuardar;
    private final JButton btnTerminar;

    private ControladorTheGame controlador;
    private int cartaSeleccionada = SIN_SELECCION;
    private JButton botonSeleccionado;


    // Constructor
    public VistaGrafica() {
        // Ventana
        this.frame = new JFrame("The Game");
        URL urlFondo = this.getClass().getResource("/ar/edu/unlu/thegame/recursos/fondo_madera.jpg");
        if (urlFondo != null) {
            Image fondo = new ImageIcon(urlFondo).getImage();
            this.frame.setContentPane(new PanelConFondo(fondo));
        } else {
            this.frame.getContentPane().setBackground(COLOR_MESA);
        }
        this.frame.setSize(1100, 750);
        this.frame.setLayout(new BorderLayout());
        this.frame.setLocationRelativeTo(null);
        this.frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        this.frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                controlador.salir();
            }
        });

        // Barra de estado (arriba)
        this.lblEstado = new JLabel("Bienvenido a The Game", SwingConstants.CENTER);
        this.lblEstado.setFont(FUENTE_BASE.deriveFont(32f));
        this.aplicarEstiloCartel(this.lblEstado);
        this.lblEstado.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        // Paneles de la mesa, el mazo, los jugadores y la mano (se llenan en cada actualización)
        this.panelMesa = new JPanel(new GridBagLayout());
        this.panelMesa.setOpaque(false);
        this.panelMesa.add(this.crearTitulo());

        this.panelMazo = new JPanel(new GridBagLayout());
        this.panelMazo.setOpaque(false);
        this.panelMazo.setPreferredSize(new Dimension(ANCHO_LATERAL, 0));
        this.panelMazo.setBorder(BorderFactory.createEmptyBorder(0, 40, 0, 0));
        this.panelMazo.setVisible(false);

        this.panelJugadores = new JPanel(new GridBagLayout());
        this.panelJugadores.setOpaque(false);
        this.panelJugadores.setPreferredSize(new Dimension(ANCHO_LATERAL, 0));
        this.panelJugadores.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 40));
        this.panelJugadores.setVisible(false);

        this.panelMano = new JPanel(new FlowLayout());
        this.panelMano.setOpaque(false);
        this.panelMano.setPreferredSize(new Dimension(0, TAMANIO_CARTA.height + 10));
        this.panelMano.setVisible(false);

        // Botones (ocultos hasta que empiece la partida)
        this.btnGuardar = new JButton("Guardar partida");
        this.aplicarEstiloBoton(this.btnGuardar);
        this.btnGuardar.setVisible(false);
        this.btnGuardar.addActionListener(e -> this.controlador.guardarPartida());

        this.btnTerminar = new JButton("Terminar turno");
        this.aplicarEstiloBoton(this.btnTerminar);
        this.btnTerminar.setVisible(false);
        this.btnTerminar.addActionListener(e -> this.controlador.terminarTurno());

        // Parte inferior: Guardar a la izquierda, la mano al centro y Terminar a la derecha
        JPanel panelGuardar = new JPanel(new GridBagLayout());
        panelGuardar.setOpaque(false);
        panelGuardar.setBorder(BorderFactory.createEmptyBorder(0, 30, 0, 0));
        panelGuardar.add(this.btnGuardar);

        JPanel panelTerminar = new JPanel(new GridBagLayout());
        panelTerminar.setOpaque(false);
        panelTerminar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 30));
        panelTerminar.add(this.btnTerminar);

        JPanel panelInferior = new JPanel(new BorderLayout());
        panelInferior.setOpaque(false);
        panelInferior.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panelInferior.add(panelGuardar, BorderLayout.WEST);
        panelInferior.add(this.panelMano, BorderLayout.CENTER);
        panelInferior.add(panelTerminar, BorderLayout.EAST);

        // Armado de la ventana
        this.frame.add(this.lblEstado, BorderLayout.NORTH);
        this.frame.add(this.panelMazo, BorderLayout.WEST);
        this.frame.add(this.panelMesa, BorderLayout.CENTER);
        this.frame.add(this.panelJugadores, BorderLayout.EAST);
        this.frame.add(panelInferior, BorderLayout.SOUTH);
    }


    // Métodos de la interfaz Vista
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
    public void mostrarSalaDeEspera() {
        List<String> jugadores = this.controlador.getNombresJugadores();
        SwingUtilities.invokeLater(() -> {
            this.lblEstado.setText("Sala de espera · Jugadores: " + String.join(", ", jugadores));

            this.panelMesa.removeAll();

            JButton btnIniciar = new JButton("Iniciar partida");
            this.aplicarEstiloBoton(btnIniciar);
            btnIniciar.addActionListener(e -> this.controlador.iniciarPartida());

            JButton btnCargar = new JButton("Cargar partida");
            this.aplicarEstiloBoton(btnCargar);
            btnCargar.addActionListener(e -> this.controlador.cargarPartida());

            JButton btnSalir = new JButton("Salir");
            this.aplicarEstiloBoton(btnSalir);
            btnSalir.addActionListener(e -> this.controlador.salirDeLaSala());

            JPanel botones = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 0));
            botones.setOpaque(false);
            botones.add(btnIniciar);
            botones.add(btnCargar);

            JPanel acciones = new JPanel(new BorderLayout(0, 20));
            acciones.setOpaque(false);
            acciones.add(botones, BorderLayout.NORTH);
            acciones.add(this.sinEstirar(btnSalir), BorderLayout.CENTER);

            JPanel portada = new JPanel(new BorderLayout(0, 50));
            portada.setOpaque(false);
            portada.add(this.sinEstirar(this.crearTitulo()), BorderLayout.NORTH);
            portada.add(acciones, BorderLayout.CENTER);
            this.panelMesa.add(portada);

            this.panelMesa.revalidate();
            this.panelMesa.repaint();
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
        int turnos = this.controlador.getTurnosJugados();
        boolean miTurno = this.controlador.esMiTurno();
        List<Carta> mano = this.controlador.getMiMano();
        Carta topeAsc = this.topeDe(TipoPila.ASCENDENTE);
        Carta topeDesc = this.topeDe(TipoPila.DESCENDENTE);
        List<String> nombres = this.controlador.getNombresJugadores();
        List<Integer> cantidades = new ArrayList<>();
        for (String nombre : nombres) {
            cantidades.add(this.controlador.getCantidadCartasDe(nombre));
        }

        SwingUtilities.invokeLater(() -> {
            this.lblEstado.setText(miTurno ? "Es TU turno" : "Turno de: " + jugadorActual);

            this.panelMazo.removeAll();
            this.panelMazo.add(this.crearMazo(cartasMazo, turnos));

            this.panelMesa.removeAll();
            this.panelMesa.add(this.crearPila(TipoPila.ASCENDENTE, topeAsc, "1"));
            this.panelMesa.add(this.crearPila(TipoPila.DESCENDENTE, topeDesc, "10"));

            this.panelJugadores.removeAll();
            this.panelJugadores.add(this.crearListaJugadores(nombres, cantidades, jugadorActual));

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

            this.btnGuardar.setVisible(true);
            this.btnTerminar.setVisible(true);
            this.btnTerminar.setEnabled(miTurno);
            this.panelMazo.setVisible(true);
            this.panelMano.setVisible(true);
            this.panelJugadores.setVisible(true);

            this.frame.revalidate();
            this.frame.repaint();
        });
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this.frame, mensaje, "The Game", JOptionPane.INFORMATION_MESSAGE));
    }

    @Override
    public void mostrarError(String mensaje) {
        SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(this.frame, mensaje, "Error", JOptionPane.ERROR_MESSAGE));
    }

    @Override
    public void mostrarVictoria() {
        this.mostrarFinDePartida("¡GANARON!", "Jugaron todas las cartas del mazo.");
    }

    @Override
    public void mostrarDerrota() {
        String jugadorActual = this.controlador.getNombreJugadorActual();
        this.mostrarFinDePartida("PERDIERON", jugadorActual + " no tiene ninguna carta que pueda jugar.");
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
        } else {
            this.frame.setTitle("The Game - " + this.controlador.getNombreJugador());
        }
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


    private JPanel crearMazo(int cartasMazo, int turnos) {
        JLabel lblMazo = new JLabel(String.valueOf(cartasMazo), SwingConstants.CENTER);
        lblMazo.setPreferredSize(TAMANIO_CARTA);
        lblMazo.setOpaque(true);
        lblMazo.setBackground(COLOR_MAZO);
        lblMazo.setForeground(java.awt.Color.WHITE);
        lblMazo.setFont(FUENTE_CARTA);
        lblMazo.setBorder(BORDE_NORMAL);
        lblMazo.setToolTipText("Cartas que quedan en el mazo");

        JLabel lblTurnos = this.crearCartel("TURNO " + turnos, 16f);

        JPanel panel = this.conTitulo("MAZO", lblMazo);
        panel.add(this.sinEstirar(lblTurnos), BorderLayout.SOUTH);
        int altoPie = lblTurnos.getPreferredSize().height + 5;
        panel.setBorder(BorderFactory.createEmptyBorder(altoPie, 20, 0, 20));
        return panel;
    }

    private JPanel crearPila(TipoPila tipo, Carta tope, String base) {
        JButton boton;
        if (tope == null) {
            boton = new JButton(base);
            boton.setBackground(COLOR_PILA_VACIA);
            boton.setForeground(java.awt.Color.GRAY);
            boton.setOpaque(true);
            boton.setBorder(BorderFactory.createDashedBorder(java.awt.Color.DARK_GRAY, 2, 6, 4, false));
        } else {
            boton = this.crearBotonCarta(tope, String.valueOf(tope.getNumero()));
        }
        boton.setPreferredSize(TAMANIO_CARTA);
        boton.setFont(FUENTE_CARTA);
        boton.addActionListener(e -> this.jugarEn(tipo));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return this.conTitulo(this.tituloDe(tipo), boton);
    }

    private JPanel crearListaJugadores(List<String> nombres, List<Integer> cantidades, String jugadorActual) {
        JLabel lblTitulo = this.crearCartel("JUGADORES", 16f);
        lblTitulo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_TEXTO_CARTEL),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));

        JPanel filas = new JPanel(new GridLayout(0, 1));
        filas.setOpaque(false);
        for (int i = 0; i < nombres.size(); i++) {
            boolean esSuTurno = nombres.get(i).equals(jugadorActual);
            filas.add(this.crearFilaJugador(nombres.get(i), cantidades.get(i), esSuTurno));
        }

        JPanel lista = new JPanel(new BorderLayout());
        lista.setOpaque(false);
        lista.add(lblTitulo, BorderLayout.NORTH);
        lista.add(filas, BorderLayout.CENTER);
        lista.setPreferredSize(new Dimension(ANCHO_LISTA_JUGADORES, lista.getPreferredSize().height));
        return lista;
    }

    private JPanel crearFilaJugador(String nombre, int cantidad, boolean esSuTurno) {
        Font fuente = new JLabel().getFont().deriveFont(Font.BOLD, 15f);

        JLabel lblPunto = new JLabel("●");
        lblPunto.setFont(fuente);
        lblPunto.setForeground(esSuTurno ? COLOR_TURNO : COLOR_CARTEL);

        JLabel lblNombre = new JLabel(nombre);
        lblNombre.setFont(fuente);
        lblNombre.setForeground(COLOR_TEXTO_CARTEL);

        JLabel lblCartas = new JLabel(cantidad + (cantidad == 1 ? " carta" : " cartas"));
        lblCartas.setFont(fuente);
        lblCartas.setForeground(COLOR_TEXTO_CARTEL);

        JPanel fila = new JPanel(new BorderLayout(8, 0));
        fila.setBackground(COLOR_CARTEL);
        fila.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        fila.add(lblPunto, BorderLayout.WEST);
        fila.add(lblNombre, BorderLayout.CENTER);
        fila.add(lblCartas, BorderLayout.EAST);
        return fila;
    }

    private JButton crearBotonCarta(Carta carta, String texto) {
        JButton boton = new JButton(texto);
        boton.setBackground(this.colorDePantalla(carta.getColor()));
        boton.setForeground(this.colorDeTexto(carta.getColor()));
        boton.setOpaque(true);
        boton.setFont(FUENTE_CARTA);
        boton.setPreferredSize(TAMANIO_CARTA);
        boton.setToolTipText(carta.getNumero() + " " + carta.getColor());
        boton.setBorder(BORDE_NORMAL);
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return boton;
    }

    private Carta topeDe(TipoPila tipo) {
        if (this.controlador.estaVaciaLaPila(tipo)) {
            return null;
        }
        return this.controlador.getTopePila(tipo);
    }

    private String tituloDe(TipoPila tipo) {
        return switch (tipo) {
            case ASCENDENTE -> "ASCENDENTE ▲";
            case DESCENDENTE -> "DESCENDENTE ▼";
        };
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


    private void mostrarFinDePartida(String titulo, String motivo) {
        int puntaje = this.controlador.getPuntaje();
        List<ResultadoPartida> ranking = this.controlador.getRanking();

        SwingUtilities.invokeLater(() -> {
            this.lblEstado.setText("Partida terminada");
            this.btnTerminar.setVisible(false);
            this.btnGuardar.setVisible(false);
            this.panelMazo.setVisible(false);
            this.panelJugadores.setVisible(false);
            this.panelMano.removeAll();
            this.panelMano.setVisible(false);

            JPanel resumen = new JPanel(new BorderLayout(0, 8));
            resumen.setOpaque(false);
            resumen.add(this.crearCartel(titulo, 32f), BorderLayout.NORTH);
            resumen.add(this.crearCartel(motivo, 16f), BorderLayout.CENTER);
            resumen.add(this.crearCartel("Puntaje: " + puntaje + " cartas sin jugar", 18f), BorderLayout.SOUTH);

            JLabel lblTop = this.crearCartel("TOP 5", 18f);
            lblTop.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_TEXTO_CARTEL),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));

            JPanel filasTop = new JPanel(new GridLayout(0, 1));
            filasTop.setOpaque(false);
            for (int i = 0; i < ranking.size(); i++) {
                JLabel fila = this.crearCartel((i + 1) + ") " + this.formatearResultado(ranking.get(i)), 14f);
                fila.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                filasTop.add(fila);
            }

            JPanel top = new JPanel(new BorderLayout());
            top.setOpaque(false);
            top.add(lblTop, BorderLayout.NORTH);
            top.add(filasTop, BorderLayout.CENTER);

            JButton btnSalir = new JButton("Salir");
            this.aplicarEstiloBoton(btnSalir);
            btnSalir.addActionListener(e -> this.controlador.salir());

            JPanel pantalla = new JPanel(new BorderLayout(0, 15));
            pantalla.setOpaque(false);
            pantalla.add(resumen, BorderLayout.NORTH);
            pantalla.add(top, BorderLayout.CENTER);
            pantalla.add(this.sinEstirar(btnSalir), BorderLayout.SOUTH);

            this.panelMesa.removeAll();
            JPanel pantallaFinal = new JPanel(new BorderLayout(0, 30));
            pantallaFinal.setOpaque(false);
            pantallaFinal.add(this.sinEstirar(this.crearTitulo()), BorderLayout.NORTH);
            pantallaFinal.add(pantalla, BorderLayout.CENTER);
            this.panelMesa.add(pantallaFinal);
            this.frame.revalidate();
            this.frame.repaint();
        });
    }

    private String formatearResultado(ResultadoPartida r) {
        String resultado = r.esVictoria() ? "Victoria" : r.getPuntaje() + " cartas sin jugar";
        return resultado + " · " + r.getTurnos() + " turnos · " + r.getJugadores()
                + " · " + r.getFecha().format(FORMATO_FECHA);
    }


    private void aplicarEstiloBoton(JButton boton) {
        boton.setPreferredSize(TAMANIO_BOTON);
        boton.setFont(FUENTE_BASE.deriveFont(26f));
        boton.setBackground(COLOR_CARTEL);
        boton.setForeground(COLOR_TEXTO_CARTEL);
        boton.setOpaque(true);
        boton.setBorder(BorderFactory.createLineBorder(COLOR_TEXTO_CARTEL, 2));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private void aplicarEstiloCartel(JLabel label) {
        label.setOpaque(true);
        label.setBackground(COLOR_CARTEL);
        label.setForeground(COLOR_TEXTO_CARTEL);
        label.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
    }

    private JLabel crearCartel(String texto, float tamanio) {
        JLabel label = new JLabel(texto, SwingConstants.CENTER);
        label.setFont(label.getFont().deriveFont(Font.BOLD, tamanio));
        this.aplicarEstiloCartel(label);
        return label;
    }

    private JPanel crearTitulo() {
        JLabel titulo = new JLabel("THE GAME", SwingConstants.CENTER);
        titulo.setFont(FUENTE_BASE.deriveFont(110f));
        titulo.setForeground(COLOR_TEXTO_CARTEL);

        JLabel subtitulo = new JLabel("(Quick and Easy)", SwingConstants.CENTER);
        subtitulo.setFont(FUENTE_BASE.deriveFont(36f));
        subtitulo.setForeground(COLOR_TEXTO_CARTEL);

        JPanel cartel = new JPanel(new BorderLayout());
        cartel.setBackground(COLOR_CARTEL);
        cartel.setBorder(BorderFactory.createEmptyBorder(10, 50, 15, 50));
        cartel.add(titulo, BorderLayout.CENTER);
        cartel.add(subtitulo, BorderLayout.SOUTH);
        return cartel;
    }

    private JPanel conTitulo(String titulo, JComponent componente) {
        JPanel panel = new JPanel(new BorderLayout(0, 5));
        JLabel lblTitulo = this.crearCartel(titulo, 16f);
        panel.add(this.sinEstirar(lblTitulo), BorderLayout.NORTH);
        panel.add(this.sinEstirar(componente), BorderLayout.CENTER);
        panel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
        panel.setOpaque(false);
        return panel;
    }

    private JPanel sinEstirar(JComponent componente) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 0));
        panel.setOpaque(false);
        panel.add(componente);
        return panel;
    }

    private static Font cargarFuente() {
        try (InputStream entrada = VistaGrafica.class.getResourceAsStream(
                "/ar/edu/unlu/thegame/recursos/BebasNeue-Regular.ttf")) {
            if (entrada != null) {
                return Font.createFont(Font.TRUETYPE_FONT, entrada);
            }
        } catch (FontFormatException | IOException e) {
            e.printStackTrace();
        }
        return new Font("Arial", Font.BOLD, 12);
    }


    // Panel que pone la imagen de madera como fondo
    private static class PanelConFondo extends JPanel {
        private final Image imagen;

        PanelConFondo(Image imagen) {
            super(new BorderLayout());
            this.imagen = imagen;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(this.imagen, 0, 0, this.getWidth(), this.getHeight(), this);
        }
    }
}
