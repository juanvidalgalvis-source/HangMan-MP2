package co.edu.univalle.poe.mvc.model;

public final class RegistroPartida {
    private final String nombreJugador;
    private final String palabra;
    private final String resultado;
    private final int errores;

    private RegistroPartida(String nombreJugador, String palabra, String resultado, int errores) {
        this.nombreJugador = nombreJugador;
        this.palabra = palabra;
        this.resultado = resultado;
        this.errores = errores;
    }

    public static RegistroPartida desdePartida(Partida partida) {
        String resultado;
        if (partida.getEstado() == Partida.Estado.VICTORIA) {
            resultado = "Victoria";
        } else if (partida.getEstado() == Partida.Estado.DERROTA) {
            resultado = "Derrota";
        } else {
            throw new IllegalStateException("Solo se pueden registrar partidas terminadas.");
        }

        return new RegistroPartida(
                partida.getNombreJugador(),
                partida.getPalabraSecreta(),
                resultado,
                Partida.INTENTOS_INICIALES - partida.getIntentosRestantes());
    }

    public String toLinea() {
        return nombreJugador + "," + palabra + "," + resultado + "," + errores;
    }
}
