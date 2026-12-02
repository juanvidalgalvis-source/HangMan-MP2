package co.edu.univalle.poe.mvc.model;

import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public final class Partida {
    public static final int INTENTOS_INICIALES = 6;

    private final String nombreJugador;
    private final String palabraSecreta;
    private final Set<Character> letrasProbadas = new HashSet<>();
    private int intentosRestantes = INTENTOS_INICIALES;
    private Estado estado = Estado.EN_CURSO;

    Partida(String nombreJugador, String palabraSecreta) {
        this.nombreJugador = nombreJugador;
        this.palabraSecreta = palabraSecreta;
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

    public Set<Character> getLetrasProbadas() {
        return Collections.unmodifiableSet(letrasProbadas);
    }

    public Estado getEstado() {
        return estado;
    }

    public boolean estaEnCurso() {
        return estado == Estado.EN_CURSO;
    }

    public String getLetraVisible(int indice) {
        char letra = palabraSecreta.charAt(indice);
        if (estado != Estado.EN_CURSO || letrasProbadas.contains(letra)) {
            return Character.toString(Character.toUpperCase(letra));
        }
        return "_";
    }

    public ResultadoIntento procesarLetra(String entrada) {
        if (!estaEnCurso()) {
            return new ResultadoIntento(ResultadoIntento.Tipo.PARTIDA_FINALIZADA, 0);
        }
        if (entrada == null || entrada.length() != 1) {
            return new ResultadoIntento(ResultadoIntento.Tipo.INVALIDA, 0);
        }

        String normalizada = entrada.toLowerCase(Locale.ROOT);
        if (normalizada.length() != 1) {
            return new ResultadoIntento(ResultadoIntento.Tipo.INVALIDA, 0);
        }
        char letra = normalizada.charAt(0);
        if (!((letra >= 'a' && letra <= 'z') || letra == 'ñ')) {
            return new ResultadoIntento(ResultadoIntento.Tipo.INVALIDA, 0);
        }

        if (!letrasProbadas.add(letra)) {
            return new ResultadoIntento(ResultadoIntento.Tipo.REPETIDA, 0);
        }

        int apariciones = contarApariciones(letra);
        if (apariciones > 0) {
            if (todasLasLetrasFueronDescubiertas()) {
                estado = Estado.VICTORIA;
                return new ResultadoIntento(ResultadoIntento.Tipo.VICTORIA, apariciones);
            }
            return new ResultadoIntento(ResultadoIntento.Tipo.ACIERTO, apariciones);
        }

        intentosRestantes--;
        if (intentosRestantes == 0) {
            estado = Estado.DERROTA;
            return new ResultadoIntento(ResultadoIntento.Tipo.DERROTA, 0);
        }
        return new ResultadoIntento(ResultadoIntento.Tipo.ERROR, 0);
    }

    private int contarApariciones(char letra) {
        int apariciones = 0;
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (palabraSecreta.charAt(i) == letra) {
                apariciones++;
            }
        }
        return apariciones;
    }

    private boolean todasLasLetrasFueronDescubiertas() {
        for (int i = 0; i < palabraSecreta.length(); i++) {
            if (!letrasProbadas.contains(palabraSecreta.charAt(i))) {
                return false;
            }
        }
        return true;
    }

    public enum Estado {
        EN_CURSO,
        VICTORIA,
        DERROTA
    }
}
