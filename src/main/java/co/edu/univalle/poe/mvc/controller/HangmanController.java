package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.Partida;
import co.edu.univalle.poe.mvc.model.RepositorioHistorial;
import co.edu.univalle.poe.mvc.model.RepositorioPalabras;
import co.edu.univalle.poe.mvc.model.ResultadoIntento;
import co.edu.univalle.poe.mvc.model.ServicioPartida;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class HangmanController {
    @FXML
    private VBox contenedorRaiz;
    @FXML
    private TextField txtNombre;
    @FXML
    private HBox casillasPalabra;
    @FXML
    private Label lblIntentos;
    @FXML
    private Label lblMensaje;
    @FXML
    private Label lblEstadoHistorial;
    @FXML
    private TextArea txtHistorial;

    private final ServicioPartida servicioPartida =
            new ServicioPartida(new RepositorioPalabras());
    private final RepositorioHistorial repositorioHistorial = new RepositorioHistorial();
    private Partida partidaActual;
    private boolean resultadoRegistrado;

    @FXML
    private void initialize() {
        contenedorRaiz.setFocusTraversable(true);
        contenedorRaiz.addEventFilter(KeyEvent.KEY_TYPED, this::procesarTecla);
    }

    @FXML
    public void nuevaPartida() {
        try {
            partidaActual = servicioPartida.iniciarPartida(txtNombre.getText());
            resultadoRegistrado = false;
            mostrarPartida();
            lblEstadoHistorial.setText("");
            contenedorRaiz.requestFocus();
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (IOException e) {
            lblMensaje.setText("No se pudo cargar palabras.txt: " + e.getMessage());
        } catch (SecurityException e) {
            lblMensaje.setText("No se tienen permisos para leer palabras.txt.");
        }
    }

    private void procesarTecla(KeyEvent evento) {
        if (partidaActual == null || !partidaActual.estaEnCurso()
                || txtNombre.isFocused() || txtHistorial.isFocused()) {
            return;
        }

        ResultadoIntento resultado = partidaActual.procesarLetra(evento.getCharacter());
        if (resultado.getTipo() == ResultadoIntento.Tipo.PARTIDA_FINALIZADA) {
            return;
        }

        actualizarTablero();
        actualizarIntentos();
        mostrarResultado(resultado, evento.getCharacter());
        registrarResultadoSiFinalizada();
        evento.consume();
    }

    @FXML
    private void verHistorial() {
        try {
            List<String> registros = repositorioHistorial.cargar();
            if (registros.isEmpty()) {
                txtHistorial.setText("Todavía no hay partidas guardadas.");
            } else {
                txtHistorial.setText(String.join(System.lineSeparator(), registros));
            }
            lblEstadoHistorial.setText("");
        } catch (IOException e) {
            lblEstadoHistorial.setText("No se pudo leer historial.txt: " + e.getMessage());
        } catch (SecurityException e) {
            lblEstadoHistorial.setText("No se tienen permisos para leer historial.txt.");
        }
        contenedorRaiz.requestFocus();
    }

    private void registrarResultadoSiFinalizada() {
        if (resultadoRegistrado || partidaActual.estaEnCurso()) {
            return;
        }

        resultadoRegistrado = true;
        try {
            repositorioHistorial.guardar(partidaActual);
            lblEstadoHistorial.setText("Resultado guardado en historial.txt.");
        } catch (IOException e) {
            lblEstadoHistorial.setText(
                    "No se pudo guardar el resultado en historial.txt: " + e.getMessage());
        } catch (SecurityException e) {
            lblEstadoHistorial.setText(
                    "No se tienen permisos para guardar el resultado en historial.txt.");
        }
    }

    private void mostrarPartida() {
        actualizarTablero();
        actualizarIntentos();
        lblMensaje.setText("Partida iniciada para " + partidaActual.getNombreJugador() + ".");
    }

    private void actualizarTablero() {
        casillasPalabra.getChildren().clear();
        for (int i = 0; i < partidaActual.getCantidadLetras(); i++) {
            Label casilla = new Label(partidaActual.getLetraVisible(i));
            casilla.setMinSize(42, 48);
            casilla.setStyle(
                    "-fx-alignment: center; -fx-border-color: #455a64; "
                            + "-fx-border-width: 0 0 2 0; -fx-font-size: 24px; "
                            + "-fx-font-weight: bold;");
            casillasPalabra.getChildren().add(casilla);
        }
    }

    private void actualizarIntentos() {
        lblIntentos.setText("Intentos restantes: "
                + partidaActual.getIntentosRestantes() + " de " + Partida.INTENTOS_INICIALES);
    }

    private void mostrarResultado(ResultadoIntento resultado, String entrada) {
        ResultadoIntento.Tipo tipo = resultado.getTipo();
        if (tipo == ResultadoIntento.Tipo.INVALIDA) {
            lblMensaje.setText("Dato inválido. Pulsa una letra de la A a la Z o Ñ.");
            return;
        }

        String letra = entrada.toUpperCase(Locale.ROOT);
        switch (tipo) {
            case REPETIDA:
                lblMensaje.setText("La letra " + letra + " ya fue probada.");
                break;
            case ACIERTO:
                lblMensaje.setText("La letra " + letra + " aparece "
                        + resultado.getApariciones() + " veces.");
                break;
            case ERROR:
                lblMensaje.setText("La letra " + letra + " no aparece en la palabra.");
                break;
            case VICTORIA:
                lblMensaje.setText("Victoria. La palabra era "
                        + partidaActual.getPalabraSecreta().toUpperCase(Locale.ROOT) + ".");
                break;
            case DERROTA:
                lblMensaje.setText("Derrota. La palabra era "
                        + partidaActual.getPalabraSecreta().toUpperCase(Locale.ROOT) + ".");
                break;
            default:
                break;
        }
    }
}
