package ar.edu.unlu.thegame.modelo;

public class PilaAscendente extends PilaDescarte {

    @Override
    public boolean admite(Carta candidata) {
        super.admite(candidata);
        if (this.estaVacia()) {
            return candidata.getNumero() > 1;
        }
        return candidata.esMayorQue(this.getTope()) || candidata.esDelMismoColorQue(this.getTope());
    }
}
