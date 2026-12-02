package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicioPartidaTest {
    @TempDir
    Path directorioTemporal;

    @Test
    void iniciaPartidaConNombreNormalizadoYSeisIntentos() throws IOException {
        Path diccionario = directorioTemporal.resolve("palabras.txt");
        Files.write(diccionario, "palabra\n".getBytes(StandardCharsets.UTF_8));
        ServicioPartida servicio = crearServicio(diccionario);

        Partida partida = servicio.iniciarPartida("  Sara  ");

        assertEquals("Sara", partida.getNombreJugador());
        assertEquals("palabra", partida.getPalabraSecreta());
        assertEquals(7, partida.getCantidadLetras());
        assertEquals(6, partida.getIntentosRestantes());
    }

    @Test
    void rechazaNombreVacioYNombreConComa() {
        ServicioPartida servicio = crearServicio(directorioTemporal.resolve("no-existe.txt"));

        assertThrows(IllegalArgumentException.class, () -> servicio.iniciarPartida("  "));
        assertThrows(IllegalArgumentException.class, () -> servicio.iniciarPartida("Ana, Maria"));
    }

    @Test
    void informaCuandoNoHayPalabrasUtilizables() throws IOException {
        Path diccionario = directorioTemporal.resolve("palabras.txt");
        Files.write(diccionario, "\nÁRBOL\n".getBytes(StandardCharsets.UTF_8));
        ServicioPartida servicio = crearServicio(diccionario);

        assertThrows(IOException.class, () -> servicio.iniciarPartida("Sara"));
    }

    @Test
    void ignoraLineasVaciasYSeleccionaUnaPalabraValida() throws IOException {
        Path diccionario = directorioTemporal.resolve("palabras.txt");
        Files.write(diccionario, "\nsol\n".getBytes(StandardCharsets.UTF_8));
        ServicioPartida servicio = crearServicio(diccionario);

        Partida partida = servicio.iniciarPartida("Sara");

        assertEquals("sol", partida.getPalabraSecreta());
    }

    @Test
    void informaCuandoFaltaElDiccionario() {
        ServicioPartida servicio = crearServicio(directorioTemporal.resolve("no-existe.txt"));

        assertThrows(IOException.class, () -> servicio.iniciarPartida("Sara"));
    }

    @Test
    void cadaPartidaNuevaEmpiezaSinLetrasProbadas() throws IOException {
        Path diccionario = directorioTemporal.resolve("palabras.txt");
        Files.write(diccionario, "palabra\n".getBytes(StandardCharsets.UTF_8));
        ServicioPartida servicio = crearServicio(diccionario);

        Partida primera = servicio.iniciarPartida("Sara");
        primera.procesarLetra("x");
        Partida nueva = servicio.iniciarPartida("Sara");

        assertEquals(6, nueva.getIntentosRestantes());
        assertFalse(nueva.getLetrasProbadas().contains('x'));
        assertEquals(Partida.Estado.EN_CURSO, nueva.getEstado());
    }

    private ServicioPartida crearServicio(Path diccionario) {
        return new ServicioPartida(
                new RepositorioPalabras(diccionario, new Random(1)));
    }
}
