package com.SistemTol.view;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        Path lokasiFXML = Path.of(
            "src",
            "main",
            "resources",
            "fxml",
            "Main.fxml"
        );

        if (!lokasiFXML.toFile().exists()) {
            throw new IOException(
                "Main.fxml tidak ditemukan: " + lokasiFXML.toAbsolutePath()
            );
        }

        FXMLLoader loader = new FXMLLoader(lokasiFXML.toUri().toURL());

        Parent root = loader.load();

        Scene scene = new Scene(root);

        stage.setTitle("Sistem Tol Jagorawi");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
