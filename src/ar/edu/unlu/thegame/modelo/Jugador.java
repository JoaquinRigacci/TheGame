package ar.edu.unlu.thegame.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Jugador implements Serializable {

    // Constantes
    private static final long serialVersionUID = 1L;
    public static final int MAXIMO_CARTAS_EN_MANO = 2;

    // Atributos
    private final String nombre;
    private final List<Carta> mano;

    // Constructor
    public Jugador(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre no puede ser nulo ni estar vacío.");
        }
        this.nombre = nombre;
        this.mano = new ArrayList<>();
    }

    // Métodos
    public String getNombre() {
        return this.nombre;
    }

    public void recibirCarta(Carta carta) {
        if (carta == null) {
            throw new IllegalArgumentException("La carta no puede ser nula.");
        }
        if (this.cantidadCartas() >= MAXIMO_CARTAS_EN_MANO) {
            throw new IllegalStateException("No se puede recibir la carta, la mano está llena.");
        }
        this.mano.add(carta);
    }

    public void jugarCarta(int posicion, PilaDescarte pila) {
        if (pila == null) {
            throw new IllegalArgumentException("La pila no puede ser nula.");
        }
        if (posicion < 0 || posicion >= this.cantidadCartas()) {
            throw new IllegalArgumentException("La posición no corresponde a ninguna carta de la mano.");
        }
        Carta carta = this.mano.get(posicion);
        pila.agregarCarta(carta);
        this.mano.remove(posicion);
    }

    public boolean puedeJugarEn(PilaDescarte pila) {
        if (pila == null) {
            throw new IllegalArgumentException("La pila no puede ser nula.");
        }
        for (Carta carta : this.mano) {
            if (pila.admite(carta)) {
                return true;
            }
        }
        return false;
    }

    public boolean tieneCartas() {
        return !this.mano.isEmpty();
    }

    public int cantidadCartas() {
        return this.mano.size();
    }

    public List<Carta> getMano() {
        return Collections.unmodifiableList(this.mano);
    }
}
