package ar.edu.unlu.thegame.modelo;

public enum TipoPila {
    ASCENDENTE {
        @Override
        public boolean admite(Carta candidata, Carta tope) {
            return candidata.esDelMismoColorQue(tope) || candidata.esMayorQue(tope);
        }

        @Override
        public boolean sinTope(Carta candidata) {
            return candidata.getNumero() > 1;
        }
    },

    DESCENDENTE {
        @Override
        public boolean admite(Carta candidata, Carta tope) {
            return candidata.esDelMismoColorQue(tope) || candidata.esMenorQue(tope);
        }

        @Override
        public boolean sinTope(Carta candidata) {
            return candidata.getNumero() < 10;
        }
    };

    public abstract boolean admite(Carta candidata, Carta tope);
    public abstract boolean sinTope(Carta candidata);
}
