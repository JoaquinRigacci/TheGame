package ar.edu.unlu.thegame.servicios;

import java.io.IOException;
import java.io.ObjectOutputStream;
import java.io.OutputStream;

public class AddableObjectOutputStream extends ObjectOutputStream {

    /** Constructor que recibe un OutputStream */
    public AddableObjectOutputStream(OutputStream out) throws IOException {
        super(out);
    }

    /** Constructor sin parámetros */
    protected AddableObjectOutputStream() throws IOException, SecurityException {
        super();
    }

    /** Redefinición del método de escribir la cabecera para que no haga nada */
    @Override
    protected void writeStreamHeader() throws IOException {
    }
}
