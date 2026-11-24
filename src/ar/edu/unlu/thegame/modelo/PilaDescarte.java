package ar.edu.unlu.thegame.modelo;

import java.util.ArrayList;
import java.util.List;

public abstract class PilaDescarte {

    // Atributos
    private final List<Carta> cartas;

    // Constructor
    protected PilaDescarte() {
        this.cartas = new ArrayList<>();
    }

    // Métodos
    public boolean admite(Carta candidata) {
        if (candidata == null) {
            throw new IllegalArgumentException("La carta candidata no puede ser nula.");
        }
        return true;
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

    public int cantidadCartas() {
        return this.cartas.size();
    }
}