package co.edu.univalle.poe.mvc;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class HangmanApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(
                HangmanApplication.class.getResource("view/hangman-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 820, 680);
        stage.setTitle("Hangman");
        stage.setScene(scene);
        stage.show();
    }
}
