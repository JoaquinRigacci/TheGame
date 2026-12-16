package ar.edu.unlu.thegame.modelo;

import java.io.Serializable;

public class Carta implements Serializable {

    // Constante
    private static final long serialVersionUID = 1L;

    // Atributos
    private final int numero;
    private final Color color;

    // Constructor
    public Carta(int numero, Color color) {
        if (numero < 1 || numero > 10) {
            throw new IllegalArgumentException("El número de la carta debe estar entre 1 y 10.");
        }
        if (color == null) {
            throw new IllegalArgumentException("El color no puede ser nulo.");
        }
        this.numero = numero;
        this.color = color;
    }

    // Getters
    public int getNumero() {
        return this.numero;
    }

    public Color getColor() {
        return this.color;
    }

    // Métodos
    public boolean esMayorQue(Carta otraCarta) {
        return this.getNumero() > otraCarta.getNumero();
    }

    public boolean esMenorQue(Carta otraCarta) {
        return this.getNumero() < otraCarta.getNumero();
    }

    public boolean esDelMismoColorQue(Carta otraCarta) {
        return this.getColor() == otraCarta.getColor();
    }
}
