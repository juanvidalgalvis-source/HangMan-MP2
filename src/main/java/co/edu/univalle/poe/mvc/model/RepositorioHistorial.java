package co.edu.univalle.poe.mvc.model;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.SeekableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class RepositorioHistorial {
    private final Path ruta;

    public RepositorioHistorial() {
        this(Path.of("historial.txt"));
    }

    RepositorioHistorial(Path ruta) {
        this.ruta = ruta;
    }

    public void guardar(Partida partida) throws IOException {
        RegistroPartida registro = RegistroPartida.desdePartida(partida);
        boolean separarRegistros = necesitaSeparador();
        try (BufferedWriter writer = Files.newBufferedWriter(
                ruta,
                StandardCharsets.UTF_8,
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND)) {
            if (separarRegistros) {
                writer.newLine();
            }
            writer.write(registro.toLinea());
            writer.newLine();
        }
    }

    private boolean necesitaSeparador() throws IOException {
        try (SeekableByteChannel canal = Files.newByteChannel(ruta, StandardOpenOption.READ)) {
            long tamano = canal.size();
            if (tamano == 0) {
                return false;
            }

            canal.position(tamano - 1);
            ByteBuffer ultimoByte = ByteBuffer.allocate(1);
            canal.read(ultimoByte);
            byte valor = ultimoByte.array()[0];
            return valor != '\n' && valor != '\r';
        } catch (NoSuchFileException e) {
            return false;
        }
    }

    public List<String> cargar() throws IOException {
        try {
            return Files.readAllLines(ruta, StandardCharsets.UTF_8)
                    .stream()
                    .filter(linea -> !linea.trim().isEmpty())
                    .collect(Collectors.toList());
        } catch (NoSuchFileException e) {
            return Collections.emptyList();
        }
    }
}
