package ar.edu.unlu.thegame.servicios;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class Serializador {

    // Atributo
    private final String nombreArchivo;

    // Constructor
    public Serializador(String nombreArchivo) {
        if (nombreArchivo == null || nombreArchivo.isBlank()) {
            throw new IllegalArgumentException("El nombre del archivo no puede ser nulo ni estar vacío.");
        }
        this.nombreArchivo = nombreArchivo;
    }

    // Métodos
    public boolean writeOneObject(Object objeto) {
        boolean respuesta = false;
        try (ObjectOutputStream salida = new ObjectOutputStream(new FileOutputStream(this.nombreArchivo))) {
            salida.writeObject(objeto);
            respuesta = true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return respuesta;
    }

    public boolean addOneObject(Object objeto) {
        boolean respuesta = false;
        try (AddableObjectOutputStream salida = new AddableObjectOutputStream(new FileOutputStream(this.nombreArchivo, true))) {
            salida.writeObject(objeto);
            respuesta = true;
        } catch (IOException e) {
            e.printStackTrace();
        }
        return respuesta;
    }

    public Object readFirstObject() {
        Object respuesta = null;
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(this.nombreArchivo))) {
            respuesta = entrada.readObject();
        } catch (FileNotFoundException e) {
            // El archivo todavía no existe: no hay ningún objeto guardado
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return respuesta;
    }

    public Object[] readObjects() {
        List<Object> objetos = new ArrayList<>();
        try (ObjectInputStream entrada = new ObjectInputStream(new FileInputStream(this.nombreArchivo))) {
            while (true) {
                objetos.add(entrada.readObject());
            }
        } catch (EOFException e) {
            // Se llegó al final del archivo: ya se leyeron todos los objetos
        } catch (FileNotFoundException e) {
            // El archivo todavía no existe: no hay ningún objeto guardado
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return objetos.toArray();
    }
}