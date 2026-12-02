package co.edu.univalle.poe.mvc.model;

import java.io.IOException;

public class ServicioPartida {
    private final RepositorioPalabras repositorioPalabras;

    public ServicioPartida(RepositorioPalabras repositorioPalabras) {
        this.repositorioPalabras = repositorioPalabras;
    }

    public Partida iniciarPartida(String nombreJugador) throws IOException {
        if (nombreJugador == null) {
            throw new IllegalArgumentException("Escribe el nombre del jugador.");
        }

        String nombre = nombreJugador.trim();
        if (nombre.isEmpty()) {
            throw new IllegalArgumentException("El nombre del jugador no puede estar vacío.");
        }
        if (nombre.contains(",")) {
            throw new IllegalArgumentException("El nombre del jugador no puede contener comas.");
        }

        return new Partida(nombre, repositorioPalabras.seleccionarPalabra());
    }
}
