package co.edu.univalle.poe.mvc.controller;

import co.edu.univalle.poe.mvc.model.Partida;
import co.edu.univalle.poe.mvc.model.RepositorioPalabras;
import co.edu.univalle.poe.mvc.model.ServicioPartida;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;

import java.io.IOException;

public class HangmanController {
    @FXML
    private TextField txtNombre;
    @FXML
    private HBox casillasPalabra;
    @FXML
    private Label lblIntentos;
    @FXML
    private Label lblMensaje;

    private final ServicioPartida servicioPartida =
            new ServicioPartida(new RepositorioPalabras());

    @FXML
    public void nuevaPartida() {
        try {
            Partida partida = servicioPartida.iniciarPartida(txtNombre.getText());
            mostrarPartida(partida);
        } catch (IllegalArgumentException e) {
            lblMensaje.setText(e.getMessage());
        } catch (IOException e) {
            lblMensaje.setText("No se pudo cargar palabras.txt: " + e.getMessage());
        } catch (SecurityException e) {
            lblMensaje.setText("No se tienen permisos para leer palabras.txt.");
        }
    }

    private void mostrarPartida(Partida partida) {
        casillasPalabra.getChildren().clear();
        for (int i = 0; i < partida.getCantidadLetras(); i++) {
            Label casilla = new Label("_");
            casilla.setMinSize(42, 48);
            casilla.setStyle(
                    "-fx-alignment: center; -fx-border-color: #455a64; "
                            + "-fx-border-width: 0 0 2 0; -fx-font-size: 24px; "
                            + "-fx-font-weight: bold;");
            casillasPalabra.getChildren().add(casilla);
        }

        lblIntentos.setText("Intentos restantes: "
                + partida.getIntentosRestantes() + " de " + Partida.INTENTOS_INICIALES);
        lblMensaje.setText("Partida iniciada para " + partida.getNombreJugador() + ".");
    }
}
