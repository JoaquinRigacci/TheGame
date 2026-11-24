package ar.edu.unlu.thegame.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class MazoTest {

    private static final int CARTAS_EN_MAZO = 50;

    private Mazo mazo;

    @BeforeEach
    void inicializarMazo() {
        this.mazo = new Mazo();
    }

    @Test
    void mazoNuevoTiene50Cartas() {
        assertEquals(CARTAS_EN_MAZO, this.mazo.cantidadCartas());
    }

    @Test
    void mazoNuevoNoEstaVacio() {
        assertFalse(this.mazo.estaVacio());
    }

    @Test
    void robarDevuelveUnaCarta() {
        assertNotNull(this.mazo.robar());
    }

    @Test
    void robarReduceLaCantidadEnUno() {
        this.mazo.robar();
        assertEquals(CARTAS_EN_MAZO - 1, this.mazo.cantidadCartas());
    }

    @Test
    void robarLas50CartasDejaElMazoVacio() {
        for (int i = 0; i < CARTAS_EN_MAZO; i++) {
            this.mazo.robar();
        }
        assertTrue(this.mazo.estaVacio());
        assertEquals(0, this.mazo.cantidadCartas());
    }

    @Test
    void robarDeMazoVacioLanzaExcepcion() {
        for (int i = 0; i < CARTAS_EN_MAZO; i++) {
            this.mazo.robar();
        }
        assertThrows(IllegalStateException.class, () -> this.mazo.robar());
    }
}