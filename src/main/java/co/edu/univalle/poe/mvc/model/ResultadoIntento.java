package co.edu.univalle.poe.mvc.model;

public final class ResultadoIntento {
    private final Tipo tipo;
    private final int apariciones;

    ResultadoIntento(Tipo tipo, int apariciones) {
        this.tipo = tipo;
        this.apariciones = apariciones;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public int getApariciones() {
        return apariciones;
    }

    public enum Tipo {
        INVALIDA,
        REPETIDA,
        ACIERTO,
        ERROR,
        VICTORIA,
        DERROTA,
        PARTIDA_FINALIZADA
    }
}
