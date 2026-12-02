package co.edu.univalle.poe.mvc.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

public class RepositorioPalabras {
    private final Path ruta;
    private final Random random;

    public RepositorioPalabras() {
        this(Path.of("palabras.txt"), new Random());
    }

    RepositorioPalabras(Path ruta, Random random) {
        this.ruta = ruta;
        this.random = random;
    }

    public String seleccionarPalabra() throws IOException {
        List<String> palabras = Files.readAllLines(ruta, StandardCharsets.UTF_8)
                .stream()
                .map(String::trim)
                .filter(palabra -> palabra.matches("[a-zñ]+"))
                .collect(Collectors.toList());

        if (palabras.isEmpty()) {
            throw new IOException("palabras.txt no contiene palabras válidas.");
        }

        return palabras.get(random.nextInt(palabras.size()));
    }
}
