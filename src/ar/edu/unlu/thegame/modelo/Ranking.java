package ar.edu.unlu.thegame.modelo;

import ar.edu.unlu.thegame.servicios.Serializador;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class Ranking {

    // Constantes
    private static final int MAXIMOS_RESULTADOS = 5;
    private static final String ARCHIVO = "ranking.dat";

    // Atributos
    private final Serializador serializador;
    private final List<ResultadoPartida> resultados;

    // Constructor
    public Ranking() {
        this.serializador = new Serializador(ARCHIVO);
        this.resultados = this.cargar();
    }

    // Métodos
    public void agregar(ResultadoPartida resultado) {
        if (resultado == null) {
            throw new IllegalArgumentException("El resultado no puede ser nulo.");
        }
        this.resultados.add(resultado);
        this.resultados.sort(Comparator.comparingInt(ResultadoPartida::getPuntaje)
                        .thenComparingInt(ResultadoPartida::getTurnos));
        while (this.resultados.size() > MAXIMOS_RESULTADOS) {
            this.resultados.removeLast();
        }
        this.guardar();
    }

    public List<ResultadoPartida> getMejores() {
        return new ArrayList<>(this.resultados);
    }

    // Métodos privados
    private List<ResultadoPartida> cargar() {
        List<ResultadoPartida> leidos = new ArrayList<>();
        for (Object objeto : this.serializador.readObjects()) {
            leidos.add((ResultadoPartida) objeto);
        }
        return leidos;
    }

    private void guardar() {
        this.serializador.writeOneObject(this.resultados.get(0));
        for (int i = 1; i < this.resultados.size(); i++) {
            this.serializador.addOneObject(this.resultados.get(i));
        }
    }
}