package co.edu.univalle.poe.mvc.model;

public final class Partida {
    public static final int INTENTOS_INICIALES = 6;

    private final String nombreJugador;
    private final String palabraSecreta;
    private final int intentosRestantes;

    Partida(String nombreJugador, String palabraSecreta) {
        this.nombreJugador = nombreJugador;
        this.palabraSecreta = palabraSecreta;
        this.intentosRestantes = INTENTOS_INICIALES;
    }

    public String getNombreJugador() {
        return nombreJugador;
    }

    public String getPalabraSecreta() {
        return palabraSecreta;
    }

    public int getCantidadLetras() {
        return palabraSecreta.length();
    }

    public int getIntentosRestantes() {
        return intentosRestantes;
    }
}
