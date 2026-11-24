package ar.edu.unlu.thegame.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartaTest {

    @Test
    void constructorRechazaNumeroMenorAUno() {
        assertThrows(IllegalArgumentException.class, () -> new Carta(0, Color.ROJO));
    }

    @Test
    void constructorRechazaNumeroMayorADiez() {
        assertThrows(IllegalArgumentException.class, () -> new Carta(11, Color.ROJO));
    }

    @Test
    void constructorPermiteNumeroUno() {
        assertDoesNotThrow(() -> new Carta(1, Color.ROJO));
    }

    @Test
    void constructorPermiteNumeroDiez() {
        assertDoesNotThrow(() -> new Carta(10, Color.ROJO));
    }

    @Test
    void getNumeroDevuelveElNumeroDeLaCarta() {
        Carta carta = new Carta(7, Color.VERDE);

        assertEquals(7, carta.getNumero());
    }

    @Test
    void esMayorQueDevuelveTrueSiElNumeroEsMayor() {
        Carta cinco = new Carta(5, Color.ROJO);
        Carta tres = new Carta(3, Color.AZUL);

        assertTrue(cinco.esMayorQue(tres));
    }

    @Test
    void esMayorQueDevuelveFalseSiElNumeroEsMenor() {
        Carta tres = new Carta(3, Color.ROJO);
        Carta cinco = new Carta(5, Color.ROJO);

        assertFalse(tres.esMayorQue(cinco));
    }

    @Test
    void esMayorQueDevuelveFalseSiLosNumerosSonIguales() {
        Carta unaCinco = new Carta(5, Color.ROJO);
        Carta otraCinco = new Carta(5, Color.AZUL);

        assertFalse(unaCinco.esMayorQue(otraCinco));
    }

    @Test
    void esMenorQueDevuelveTrueSiElNumeroEsMenor() {
        Carta tres = new Carta(3, Color.ROJO);
        Carta cinco = new Carta(5, Color.AZUL);

        assertTrue(tres.esMenorQue(cinco));
    }

    @Test
    void esMenorQueDevuelveFalseSiElNumeroEsMayor() {
        Carta cinco = new Carta(5, Color.ROJO);
        Carta tres = new Carta(3, Color.AZUL);

        assertFalse(cinco.esMenorQue(tres));
    }

    @Test
    void esMenorQueDevuelveFalseSiLosNumerosSonIguales() {
        Carta unaCinco = new Carta(5, Color.ROJO);
        Carta otraCinco = new Carta(5, Color.AZUL);

        assertFalse(unaCinco.esMenorQue(otraCinco));
    }

    @Test
    void constructorRechazaColorNulo() {
        assertThrows(IllegalArgumentException.class, () -> new Carta(5, null));
    }

    @Test
    void getColorDevuelveElColorDeLaCarta() {
        Carta carta = new Carta(7, Color.VERDE);

        assertEquals(Color.VERDE, carta.getColor());
    }

    @Test
    void esDelMismoColorQueDevuelveTrueSiElColorEsIgual() {
        Carta tresRoja = new Carta(3, Color.ROJO);
        Carta cincoRoja = new Carta(5, Color.ROJO);

        assertTrue(tresRoja.esDelMismoColorQue(cincoRoja));
    }

    @Test
    void esDelMismoColorQueDevuelveFalseSiElColorEsDistinto() {
        Carta tresRoja = new Carta(3, Color.ROJO);
        Carta tresAzul = new Carta(3, Color.AZUL);

        assertFalse(tresRoja.esDelMismoColorQue(tresAzul));
    }
}