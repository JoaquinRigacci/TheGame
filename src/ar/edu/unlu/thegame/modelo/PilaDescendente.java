package ar.edu.unlu.thegame.modelo;

public class PilaDescendente extends PilaDescarte {
    @Override
    public boolean admite(Carta candidata) {
        super.admite(candidata);
        if (this.estaVacia()) {
            return candidata.getNumero() < 10;
        }
        return candidata.esMenorQue(this.getTope()) || candidata.esDelMismoColorQue(this.getTope());
    }
}
