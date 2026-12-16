package ar.edu.unlu.thegame.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class PilaDescarte implements Serializable {

    // Constante
    private static final long serialVersionUID = 1L;

    // Atributos
    private final TipoPila tipo;
    private final List<Carta> cartas;

    // Constructor
    public PilaDescarte(TipoPila tipo) {
        if (tipo == null) {
            throw new IllegalArgumentException("El tipo de pila no puede ser nulo.");
        }
        this.tipo = tipo;
        this.cartas = new ArrayList<>();
    }

    // Métodos
    public boolean admite(Carta candidata) {
        if (candidata == null) {
            throw new IllegalArgumentException("La carta candidata no puede ser nula.");
        }
        if (this.estaVacia()) {
            return this.tipo.sinTope(candidata);
        }
        return this.tipo.admite(candidata, this.getTope());
    }

    public void agregarCarta(Carta carta) {
        if (carta == null) {
            throw new IllegalArgumentException("La carta a agregar no puede ser nula.");
        }
        if (!this.admite(carta)) {
            throw new IllegalArgumentException("La carta no puede jugarse sobre esta pila.");
        }
        this.cartas.add(carta);
    }

    public boolean estaVacia() {
        return this.cartas.isEmpty();
    }

    public Carta getTope() {
        if (this.estaVacia()) {
            throw new IllegalStateException("La pila está vacía y no tiene tope.");
        }
        return this.cartas.getLast();
    }
}