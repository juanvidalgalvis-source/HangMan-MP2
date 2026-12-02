package co.edu.univalle.poe.mvc.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RepositorioHistorialTest {
    @TempDir
    Path directorioTemporal;

    @Test
    void agregaPartidasAlFinalConElFormatoYErroresCorrectos() throws IOException {
        Path ruta = directorioTemporal.resolve("historial.txt");
        Files.write(ruta, Collections.singletonList("Anterior,sol,Victoria,1"),
                StandardCharsets.UTF_8);
        RepositorioHistorial repositorio = new RepositorioHistorial(ruta);

        Partida victoria = new Partida("Sara", "palabra");
        victoria.procesarLetra("x");
        "palabr".chars().forEach(letra -> victoria.procesarLetra(
                Character.toString((char) letra)));
        repositorio.guardar(victoria);

        Partida derrota = new Partida("Luis", "sol");
        "abcdef".chars().forEach(letra -> derrota.procesarLetra(
                Character.toString((char) letra)));
        repositorio.guardar(derrota);

        assertEquals(Arrays.asList(
                "Anterior,sol,Victoria,1",
                "Sara,palabra,Victoria,1",
                "Luis,sol,Derrota,6"),
                repositorio.cargar());
    }

    @Test
    void devuelveVacioSiAunNoExisteHistorial() throws IOException {
        RepositorioHistorial repositorio =
                new RepositorioHistorial(directorioTemporal.resolve("historial.txt"));

        assertEquals(Collections.emptyList(), repositorio.cargar());
    }

    @Test
    void separaElNuevoRegistroSiElArchivoAnteriorNoTerminaEnSaltoDeLinea() throws IOException {
        Path ruta = directorioTemporal.resolve("historial.txt");
        Files.write(ruta, "Anterior,sol,Victoria,1".getBytes(StandardCharsets.UTF_8));
        RepositorioHistorial repositorio = new RepositorioHistorial(ruta);
        Partida partida = new Partida("Sara", "sol");
        partida.procesarLetra("s");
        partida.procesarLetra("o");
        partida.procesarLetra("l");

        repositorio.guardar(partida);

        assertEquals(Arrays.asList(
                "Anterior,sol,Victoria,1",
                "Sara,sol,Victoria,0"),
                repositorio.cargar());
    }

    @Test
    void noPermiteGuardarPartidasQueSiguenEnCurso() {
        RepositorioHistorial repositorio =
                new RepositorioHistorial(directorioTemporal.resolve("historial.txt"));

        assertThrows(IllegalStateException.class,
                () -> repositorio.guardar(new Partida("Sara", "palabra")));
    }

    @Test
    void propagaErroresDeEscritura() throws IOException {
        Path rutaDirectorio = Files.createDirectory(directorioTemporal.resolve("directorio"));
        RepositorioHistorial repositorio = new RepositorioHistorial(rutaDirectorio);
        Partida partida = new Partida("Sara", "sol");
        "abcdef".chars().forEach(letra -> partida.procesarLetra(
                Character.toString((char) letra)));

        assertThrows(IOException.class, () -> repositorio.guardar(partida));
    }
}
