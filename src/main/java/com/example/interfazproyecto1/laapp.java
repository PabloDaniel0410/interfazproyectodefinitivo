package com.example.interfazproyecto1;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class laapp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        FXMLLoader loader = new FXMLLoader(
                laapp.class.getResource("paginabdprincipal.fxml")
        );

        Scene scene = new Scene(loader.load());

        scene.getStylesheets().add(
                laapp.class.getResource(
                        "/com/example/interfazproyecto1/styles.css"
                ).toExternalForm()
        );

        stage.setScene(scene);
        stage.setTitle("Xarxa de llibres");
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}