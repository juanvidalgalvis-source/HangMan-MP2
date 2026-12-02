package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PartidaTest {
    @Test
    void revelaTodasLasAparicionesYNoDistingueMayusculas() {
        Partida partida = new Partida("Sara", "palabra");

        ResultadoIntento resultado = partida.procesarLetra("A");

        assertEquals(ResultadoIntento.Tipo.ACIERTO, resultado.getTipo());
        assertEquals(3, resultado.getApariciones());
        assertEquals("A", partida.getLetraVisible(1));
        assertEquals("A", partida.getLetraVisible(3));
        assertEquals("A", partida.getLetraVisible(6));
        assertEquals("_", partida.getLetraVisible(0));
        assertEquals(6, partida.getIntentosRestantes());
    }

    @Test
    void admiteEnyeYLaNormaliza() {
        Partida partida = new Partida("Sara", "mañana");

        ResultadoIntento resultado = partida.procesarLetra("Ñ");

        assertEquals(ResultadoIntento.Tipo.ACIERTO, resultado.getTipo());
        assertEquals(1, resultado.getApariciones());
        assertEquals("Ñ", partida.getLetraVisible(2));
    }

    @Test
    void errorRepeticionYDatoInvalidoActualizanSoloLoQueCorresponde() {
        Partida partida = new Partida("Sara", "palabra");

        assertEquals(ResultadoIntento.Tipo.ERROR, partida.procesarLetra("x").getTipo());
        assertEquals(5, partida.getIntentosRestantes());
        assertEquals(ResultadoIntento.Tipo.REPETIDA, partida.procesarLetra("X").getTipo());
        assertEquals(ResultadoIntento.Tipo.INVALIDA, partida.procesarLetra("4").getTipo());
        assertEquals(ResultadoIntento.Tipo.INVALIDA, partida.procesarLetra("á").getTipo());
        assertEquals(5, partida.getIntentosRestantes());
        assertEquals(1, partida.getLetrasProbadas().size());
    }

    @Test
    void descubreVictoriaYRechazaCambiosPosteriores() {
        Partida partida = new Partida("Sara", "palabra");

        partida.procesarLetra("p");
        partida.procesarLetra("a");
        partida.procesarLetra("l");
        partida.procesarLetra("b");
        ResultadoIntento resultado = partida.procesarLetra("r");
        int letrasProbadasAlFinal = partida.getLetrasProbadas().size();

        assertEquals(ResultadoIntento.Tipo.VICTORIA, resultado.getTipo());
        assertEquals(Partida.Estado.VICTORIA, partida.getEstado());
        assertEquals(6, partida.getIntentosRestantes());
        assertEquals("P", partida.getLetraVisible(0));
        assertEquals("A", partida.getLetraVisible(1));
        assertEquals(ResultadoIntento.Tipo.PARTIDA_FINALIZADA,
                partida.procesarLetra("x").getTipo());
        assertEquals(letrasProbadasAlFinal, partida.getLetrasProbadas().size());
        assertEquals(Partida.Estado.VICTORIA, partida.getEstado());
    }

    @Test
    void pierdeAlSextoErrorRevelaLaPalabraYBloqueaJugadas() {
        Partida partida = new Partida("Sara", "palabra");
        String errores = "xzqwey";

        for (int i = 0; i < errores.length() - 1; i++) {
            assertEquals(ResultadoIntento.Tipo.ERROR,
                    partida.procesarLetra(Character.toString(errores.charAt(i))).getTipo());
        }
        ResultadoIntento resultado =
                partida.procesarLetra(Character.toString(errores.charAt(errores.length() - 1)));

        assertEquals(ResultadoIntento.Tipo.DERROTA, resultado.getTipo());
        assertEquals(0, partida.getIntentosRestantes());
        assertEquals(Partida.Estado.DERROTA, partida.getEstado());
        assertEquals("P", partida.getLetraVisible(0));
        assertEquals("A", partida.getLetraVisible(1));
        assertFalse(partida.estaEnCurso());
        assertEquals(ResultadoIntento.Tipo.PARTIDA_FINALIZADA,
                partida.procesarLetra("a").getTipo());
        assertTrue(partida.getLetrasProbadas().contains('y'));
    }
}
